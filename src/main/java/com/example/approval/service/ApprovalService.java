package com.example.approval.service;

import com.example.approval.dto.ApprovalHistoryItemDTO;
import com.example.approval.dto.ProcessNodeDTO;
import com.example.approval.dto.ProcessNodeEntryDTO;
import com.example.approval.enums.RuleApprovalStatus;
import com.example.approval.mapper.ApprovalRecordMapper;
import com.example.approval.mapper.RuleMapper;
import com.example.approval.model.ApprovalRecord;
import com.example.approval.model.Rule;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class ApprovalService {

    private final RuleMapper ruleMapper;
    private final ApprovalRecordMapper approvalRecordMapper;

    public ApprovalService(RuleMapper ruleMapper, ApprovalRecordMapper approvalRecordMapper) {
        this.ruleMapper = ruleMapper;
        this.approvalRecordMapper = approvalRecordMapper;
    }

    /**
     * 提交审批：
     * - 标记上一轮未审批的审批人为上一轮（creator_flag=3）
     * - 追加一条提交者记录（creator_flag=1，status=1）
     * - 批量追加审批人记录（creator_flag=2，status=1），创建时间逐毫秒递增，晚于提交者时间
     * - 将规则状态更新为待审批
     */
    @org.springframework.transaction.annotation.Transactional
    public void submitApproval(Long ruleId, com.example.approval.dto.SubmitApprovalRequest request) {
        java.sql.Timestamp submitTs = new java.sql.Timestamp(System.currentTimeMillis());
        int __approverIndex = 0;

        // 标记上一轮未完成审批的审批人
        approvalRecordMapper.markOldPendingApproversAsPrevious(ruleId);

        // 插入提交者记录
        ApprovalRecord submitRecord = new ApprovalRecord();
        submitRecord.setRuleId(ruleId);
        submitRecord.setStatus(1); // 待审批
        submitRecord.setUserId(request.getSubmitterUserId());
        submitRecord.setUserName(request.getSubmitterUserName());
        submitRecord.setRemark(request.getRemark());
        submitRecord.setOpinion(request.getOpinion());
        submitRecord.setCreateTime(submitTs);
        submitRecord.setUpdateTime(null);
        submitRecord.setCreatorFlag(1); // 提交者
        approvalRecordMapper.insertApprovalRecord(submitRecord);

        // 批量插入审批人记录
        List<ApprovalRecord> approverRecords = new ArrayList<>();
        if (request.getApprovers() != null) {
            for (com.example.approval.dto.SubmitApprovalRequest.Approver a : request.getApprovers()) {
                ApprovalRecord r = new ApprovalRecord();
                r.setRuleId(ruleId);
                r.setStatus(1); // 待审批
                r.setUserId(a.getUserId());
                r.setUserName(a.getUserName());
                r.setRemark(null);
                r.setOpinion(null);
                r.setCreateTime(new java.sql.Timestamp(submitTs.getTime() + (++__approverIndex))); // 晚于提交者且唯一
                r.setUpdateTime(null);
                r.setCreatorFlag(2); // 审批者
                approverRecords.add(r);
            }
        }
        if (!approverRecords.isEmpty()) {
            approvalRecordMapper.batchInsertApprovalRecords(approverRecords);
        }

        // 更新规则状态为待审批
        ruleMapper.updateApprovalStatus(ruleId, RuleApprovalStatus.PENDING.getCode(), null);
    }

    /**
     * 审批历史（按时间降序）：提交记录 + 审批结果（通过/驳回）
     */
    public List<ApprovalHistoryItemDTO> getApprovalHistory(Long ruleId) {
        List<ApprovalRecord> records = approvalRecordMapper.listSubmitApproveRejectHistory(ruleId);
        List<ApprovalHistoryItemDTO> list = new ArrayList<>(records.size());
        for (ApprovalRecord r : records) {
            ApprovalHistoryItemDTO dto = new ApprovalHistoryItemDTO();
            dto.setRecordId(r.getId());
            dto.setRuleId(r.getRuleId());
            dto.setStatus(r.getStatus());
            dto.setUserId(r.getUserId());
            dto.setUserName(r.getUserName());
            dto.setRemark(r.getRemark());
            dto.setOpinion(r.getOpinion());
            dto.setCreateTime(r.getCreateTime());
            dto.setUpdateTime(r.getUpdateTime());
            dto.setCreatorFlag(r.getCreatorFlag());
            list.add(dto);
        }
        return list;
    }

    /**
     * 流程节点：固定三个节点
     * 1 提审：规则状态为1/2/3视为已提交，取最近一次提交记录，颜色蓝色
     * 2 审批过程：待审批展示所有审批人姓名（颜色蓝色）；通过/驳回展示审批人及审批时间+意见（颜色蓝色）
     * 3 完成：规则状态为通过蓝色/驳回红色；待审批未完成灰色
     */
    public List<ProcessNodeDTO> getProcessNodes(Long ruleId) {
        Rule rule = ruleMapper.selectById(ruleId);
        RuleApprovalStatus ruleStatus = RuleApprovalStatus.from(rule == null ? null : rule.getApprovalStatus());

        List<ProcessNodeDTO> nodes = new ArrayList<>(3);

        // Node 1: 提审
        ProcessNodeDTO node1 = new ProcessNodeDTO();
        node1.setNodeId(1);
        node1.setTitle("提审");
        node1.setColor("gray");
        if (ruleStatus == RuleApprovalStatus.PENDING || ruleStatus == RuleApprovalStatus.APPROVED || ruleStatus == RuleApprovalStatus.REJECTED) {
            node1.setStatusText("已提交");
            node1.setColor("blue");
            ApprovalRecord submit = approvalRecordMapper.selectLatestSubmitRecord(ruleId);
            if (submit != null) {
                ProcessNodeEntryDTO entry = new ProcessNodeEntryDTO();
                entry.setName(submit.getUserName());
                entry.setTime(submit.getCreateTime());
                entry.setStatus(1);
                entry.setOpinion(submit.getOpinion());
                node1.setEntries(Collections.singletonList(entry));
            } else {
                node1.setEntries(Collections.emptyList());
            }
        } else {
            node1.setStatusText("未提交");
            node1.setEntries(Collections.emptyList());
        }
        nodes.add(node1);

        // Node 2: 审批过程
        ProcessNodeDTO node2 = new ProcessNodeDTO();
        node2.setNodeId(2);
        node2.setTitle("审批过程");
        node2.setColor("gray");
        if (ruleStatus == RuleApprovalStatus.PENDING) {
            node2.setStatusText("审批中");
            node2.setColor("blue");
            List<ApprovalRecord> pendingApprovers = approvalRecordMapper.listPendingApprovers(ruleId);
            List<ProcessNodeEntryDTO> entries = new ArrayList<>();
            for (ApprovalRecord r : pendingApprovers) {
                ProcessNodeEntryDTO e = new ProcessNodeEntryDTO();
                e.setName(r.getUserName());
                e.setStatus(1);
                e.setTime(null); // 待审批不展示时间
                e.setOpinion(null);
                entries.add(e);
            }
            node2.setEntries(entries);
        } else if (ruleStatus == RuleApprovalStatus.APPROVED || ruleStatus == RuleApprovalStatus.REJECTED) {
            node2.setStatusText(ruleStatus == RuleApprovalStatus.APPROVED ? "已通过" : "已驳回");
            node2.setColor("blue");
            List<ApprovalRecord> finished = approvalRecordMapper.listFinishedApprovals(ruleId);
            List<ProcessNodeEntryDTO> entries = new ArrayList<>();
            for (ApprovalRecord r : finished) {
                ProcessNodeEntryDTO e = new ProcessNodeEntryDTO();
                e.setName(r.getUserName());
                e.setStatus(r.getStatus()); // 2或3
                e.setTime(r.getUpdateTime()); // 审批时间
                e.setOpinion(r.getOpinion());
                entries.add(e);
            }
            node2.setEntries(entries);
        } else {
            node2.setStatusText("未开始");
            node2.setEntries(Collections.emptyList());
        }
        nodes.add(node2);

        // Node 3: 完成
        ProcessNodeDTO node3 = new ProcessNodeDTO();
        node3.setNodeId(3);
        node3.setTitle("完成");
        if (ruleStatus == RuleApprovalStatus.APPROVED) {
            node3.setStatusText("已通过");
            node3.setColor("blue");
        } else if (ruleStatus == RuleApprovalStatus.REJECTED) {
            node3.setStatusText("已驳回");
            node3.setColor("red");
        } else {
            node3.setStatusText("未完成");
            node3.setColor("gray");
        }
        node3.setEntries(Collections.emptyList());
        nodes.add(node3);

        return nodes;
    }

    /**
     * 审批通过操作：更新审批人记录为通过，评估并更新规则状态
     */
    @org.springframework.transaction.annotation.Transactional
    public void approve(Long ruleId, Long approverUserId, String opinion, String remark) {
        handleApprovalAction(ruleId, approverUserId, opinion, remark, 2);
    }

    /**
     * 审批驳回操作：更新审批人记录为驳回，规则直接置为驳回
     */
    @org.springframework.transaction.annotation.Transactional
    public void reject(Long ruleId, Long approverUserId, String opinion, String remark) {
        handleApprovalAction(ruleId, approverUserId, opinion, remark, 3);
    }
    /**
     * 通用审批处理：先校验规则状态，再更新审批记录与规则状态
     * newStatus: 2=通过，3=驳回
     */
    private void handleApprovalAction(Long ruleId, Long approverUserId, String opinion, String remark, int newStatus) {
        // 规则状态校验：已通过或已驳回不可再审批
        Rule rule = ruleMapper.selectById(ruleId);
        RuleApprovalStatus current = RuleApprovalStatus.from(rule == null ? null : rule.getApprovalStatus());
        if (current == RuleApprovalStatus.APPROVED || current == RuleApprovalStatus.REJECTED) {
            return;
        }

        ApprovalRecord rec = approvalRecordMapper.selectPendingApprover(ruleId, approverUserId);
        if (rec == null) {
            return; // 无待审批记录，直接返回或抛业务异常
        }

        java.sql.Timestamp now = new java.sql.Timestamp(System.currentTimeMillis());
        approvalRecordMapper.updateRecordStatus(rec.getId(), newStatus, opinion, remark, now);

        // 直接置规则状态
        if (newStatus == 2) {
            ruleMapper.updateApprovalStatus(ruleId, RuleApprovalStatus.APPROVED.getCode(), now);
        } else {
            ruleMapper.updateApprovalStatus(ruleId, RuleApprovalStatus.REJECTED.getCode(), now);
        }
    }
}