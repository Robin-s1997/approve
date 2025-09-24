package com.example.approval.service;

import com.example.approval.dto.ApprovalHistoryItemDTO;
import com.example.approval.dto.ProcessNodeDTO;
import com.example.approval.dto.SubmitApprovalRequest;
import com.example.approval.enums.RuleApprovalStatus;
import com.example.approval.mapper.ApprovalRecordMapper;
import com.example.approval.mapper.RuleMapper;
import com.example.approval.model.ApprovalRecord;
import com.example.approval.model.Rule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("ApprovalService 单元测试")
@ExtendWith(MockitoExtension.class)
class ApprovalServiceTest {

    private RuleMapper ruleMapper;
    private ApprovalRecordMapper approvalRecordMapper;
    private ApprovalService service;

    @BeforeEach
    void setup() {
        ruleMapper = mock(RuleMapper.class);
        approvalRecordMapper = mock(ApprovalRecordMapper.class);
        service = new ApprovalService(ruleMapper, approvalRecordMapper);
    }

    @Test
    @DisplayName("提交审批：标记上一轮、插入提交者与审批人、更新规则为待审批")
    void submitApproval_marksPreviousPendingApprovers_insertsSubmitter_and_approvers_and_updatesRuleToPending() {
        Long ruleId = 1L;
        SubmitApprovalRequest req = new SubmitApprovalRequest();
        req.setSubmitterUserId(100L);
        req.setSubmitterUserName("Admin");
        req.setRemark("remark");
        req.setOpinion("opinion");
        SubmitApprovalRequest.Approver a1 = new SubmitApprovalRequest.Approver();
        a1.setUserId(201L); a1.setUserName("A");
        SubmitApprovalRequest.Approver a2 = new SubmitApprovalRequest.Approver();
        a2.setUserId(202L); a2.setUserName("B");
        req.setApprovers(Arrays.asList(a1, a2));

        // act
        service.submitApproval(ruleId, req);

        // verify previous pending marked
        verify(approvalRecordMapper).markOldPendingApproversAsPrevious(ruleId);
        // verify submitter insert
        ArgumentCaptor<ApprovalRecord> submitCaptor = ArgumentCaptor.forClass(ApprovalRecord.class);
        verify(approvalRecordMapper).insertApprovalRecord(submitCaptor.capture());
        ApprovalRecord submit = submitCaptor.getValue();
        assertEquals(ruleId, submit.getRuleId());
        assertEquals(Integer.valueOf(1), submit.getStatus());
        assertEquals(Long.valueOf(100L), submit.getUserId());
        assertEquals("Admin", submit.getUserName());
        assertEquals(Integer.valueOf(1), submit.getCreatorFlag());
        assertNotNull(submit.getCreateTime());

        // verify approvers batch insert
        ArgumentCaptor<List<ApprovalRecord>> approverCaptor = ArgumentCaptor.forClass(List.class);
        verify(approvalRecordMapper).batchInsertApprovalRecords(approverCaptor.capture());
        List<ApprovalRecord> approverRecords = approverCaptor.getValue();
        assertEquals(2, approverRecords.size());
        assertTrue(approverRecords.stream().allMatch(r -> r.getStatus() == 1 && r.getCreatorFlag() == 2));
        // 时间校验：审批人创建时间晚于提交者且唯一
        Timestamp submitTs = submit.getCreateTime();
        Timestamp t1 = approverRecords.get(0).getCreateTime();
        Timestamp t2 = approverRecords.get(1).getCreateTime();
        assertTrue(t1.after(submitTs));
        assertTrue(t2.after(submitTs));
        assertNotEquals(t1.getTime(), t2.getTime());

        // rule updated to pending
        verify(ruleMapper).updateApprovalStatus(ruleId, RuleApprovalStatus.PENDING.getCode(), null);
    }

    @Test
    @DisplayName("审批通过：更新记录并将规则直接置为通过（规则未结束时）")
    void approve_updatesRecord_and_setsRuleApproved_if_rule_not_finished() {
        Long ruleId = 2L; Long approverUserId = 201L;
        Rule rule = new Rule(); rule.setId(ruleId); rule.setApprovalStatus(RuleApprovalStatus.PENDING.getCode());
        when(ruleMapper.selectById(ruleId)).thenReturn(rule);
        ApprovalRecord pending = new ApprovalRecord();
        pending.setId(11L); pending.setRuleId(ruleId); pending.setUserId(approverUserId); pending.setStatus(1); pending.setCreatorFlag(2);
        when(approvalRecordMapper.selectPendingApprover(ruleId, approverUserId)).thenReturn(pending);

        service.approve(ruleId, approverUserId, "ok", "remark");

        // record update
        verify(approvalRecordMapper).updateRecordStatus(eq(11L), eq(2), eq("ok"), eq("remark"), any(Timestamp.class));
        // rule set approved
        verify(ruleMapper).updateApprovalStatus(eq(ruleId), eq(RuleApprovalStatus.APPROVED.getCode()), any(Timestamp.class));
    }

    @Test
    @DisplayName("审批通过：若规则已结束则不执行任何操作")
    void approve_doesNothing_if_ruleAlreadyFinished() {
        Long ruleId = 2L; Long approverUserId = 201L;
        Rule rule = new Rule(); rule.setId(ruleId); rule.setApprovalStatus(RuleApprovalStatus.APPROVED.getCode());
        when(ruleMapper.selectById(ruleId)).thenReturn(rule);

        service.approve(ruleId, approverUserId, "ok", "remark");

        verify(approvalRecordMapper, never()).selectPendingApprover(anyLong(), anyLong());
        verify(approvalRecordMapper, never()).updateRecordStatus(anyLong(), anyInt(), anyString(), anyString(), any());
        verify(ruleMapper, never()).updateApprovalStatus(anyLong(), anyInt(), any());
    }

    @Test
    @DisplayName("审批驳回：更新记录并将规则直接置为驳回（规则未结束时）")
    void reject_updatesRecord_and_setsRuleRejected_if_rule_not_finished() {
        Long ruleId = 3L; Long approverUserId = 301L;
        Rule rule = new Rule(); rule.setId(ruleId); rule.setApprovalStatus(RuleApprovalStatus.PENDING.getCode());
        when(ruleMapper.selectById(ruleId)).thenReturn(rule);
        ApprovalRecord pending = new ApprovalRecord();
        pending.setId(21L); pending.setRuleId(ruleId); pending.setUserId(approverUserId); pending.setStatus(1); pending.setCreatorFlag(2);
        when(approvalRecordMapper.selectPendingApprover(ruleId, approverUserId)).thenReturn(pending);

        service.reject(ruleId, approverUserId, "no", "remark");

        verify(approvalRecordMapper).updateRecordStatus(eq(21L), eq(3), eq("no"), eq("remark"), any(Timestamp.class));
        verify(ruleMapper).updateApprovalStatus(eq(ruleId), eq(RuleApprovalStatus.REJECTED.getCode()), any(Timestamp.class));
    }

    @Test
    @DisplayName("审批驳回：若规则已结束则不执行任何操作")
    void reject_doesNothing_if_ruleAlreadyFinished() {
        Long ruleId = 3L; Long approverUserId = 301L;
        Rule rule = new Rule(); rule.setId(ruleId); rule.setApprovalStatus(RuleApprovalStatus.REJECTED.getCode());
        when(ruleMapper.selectById(ruleId)).thenReturn(rule);

        service.reject(ruleId, approverUserId, "no", "remark");

        verify(approvalRecordMapper, never()).selectPendingApprover(anyLong(), anyLong());
        verify(approvalRecordMapper, never()).updateRecordStatus(anyLong(), anyInt(), anyString(), anyString(), any());
        verify(ruleMapper, never()).updateApprovalStatus(anyLong(), anyInt(), any());
    }

    @Test
    @DisplayName("流程节点：待审批时 Node1/Node2 蓝色，Node2展示待审批人")
    void getProcessNodes_pending_showsNode1Blue_Node2Blue_withPendingApprovers() {
        Long ruleId = 4L;
        Rule rule = new Rule(); rule.setId(ruleId); rule.setApprovalStatus(RuleApprovalStatus.PENDING.getCode());
        when(ruleMapper.selectById(ruleId)).thenReturn(rule);
        ApprovalRecord latestSubmit = new ApprovalRecord();
        latestSubmit.setUserName("Admin"); latestSubmit.setCreateTime(new Timestamp(System.currentTimeMillis())); latestSubmit.setOpinion("op");
        when(approvalRecordMapper.selectLatestSubmitRecord(ruleId)).thenReturn(latestSubmit);
        ApprovalRecord p1 = new ApprovalRecord(); p1.setUserName("A");
        ApprovalRecord p2 = new ApprovalRecord(); p2.setUserName("B");
        when(approvalRecordMapper.listPendingApprovers(ruleId)).thenReturn(Arrays.asList(p1, p2));

        List<ProcessNodeDTO> nodes = service.getProcessNodes(ruleId);

        assertEquals(3, nodes.size());
        assertEquals("已提交", nodes.get(0).getStatusText());
        assertEquals("blue", nodes.get(0).getColor());
        assertEquals("审批中", nodes.get(1).getStatusText());
        assertEquals("blue", nodes.get(1).getColor());
        assertEquals(2, nodes.get(1).getEntries().size());
        assertEquals("未完成", nodes.get(2).getStatusText());
    }

    @Test
    @DisplayName("流程节点：完成时 Node2 蓝色展示已审批详情，Node3按结果着色")
    void getProcessNodes_finished_showsNode2Blue_withFinishedDetails_andNode3Colored() {
        Long ruleId = 5L;
        Rule rule = new Rule(); rule.setId(ruleId); rule.setApprovalStatus(RuleApprovalStatus.APPROVED.getCode());
        when(ruleMapper.selectById(ruleId)).thenReturn(rule);
        ApprovalRecord finished1 = new ApprovalRecord(); finished1.setUserName("A"); finished1.setStatus(2); finished1.setUpdateTime(new Timestamp(System.currentTimeMillis())); finished1.setOpinion("ok");
        ApprovalRecord finished2 = new ApprovalRecord(); finished2.setUserName("B"); finished2.setStatus(3); finished2.setUpdateTime(new Timestamp(System.currentTimeMillis())); finished2.setOpinion("no");
        when(approvalRecordMapper.listFinishedApprovals(ruleId)).thenReturn(Arrays.asList(finished1, finished2));

        List<ProcessNodeDTO> nodes = service.getProcessNodes(ruleId);

        assertEquals("已通过", nodes.get(1).getStatusText());
        assertEquals("blue", nodes.get(1).getColor());
        assertEquals(2, nodes.get(1).getEntries().size());
        assertEquals("已通过", nodes.get(2).getStatusText());
        assertEquals("blue", nodes.get(2).getColor());
    }

    @Test
    @DisplayName("审批历史：包含提交/通过/驳回记录")
    void getApprovalHistory_returnsSubmit_and_approved_or_rejected_records() {
        Long ruleId = 6L;
        ApprovalRecord submit = new ApprovalRecord(); submit.setId(1L); submit.setRuleId(ruleId); submit.setCreatorFlag(1); submit.setStatus(1); submit.setCreateTime(new Timestamp(System.currentTimeMillis()));
        ApprovalRecord approved = new ApprovalRecord(); approved.setId(2L); approved.setRuleId(ruleId); approved.setCreatorFlag(2); approved.setStatus(2); approved.setUpdateTime(new Timestamp(System.currentTimeMillis()));
        ApprovalRecord rejected = new ApprovalRecord(); rejected.setId(3L); rejected.setRuleId(ruleId); rejected.setCreatorFlag(2); rejected.setStatus(3); rejected.setUpdateTime(new Timestamp(System.currentTimeMillis()));
        when(approvalRecordMapper.listSubmitApproveRejectHistory(ruleId)).thenReturn(Arrays.asList(submit, approved, rejected));

        List<ApprovalHistoryItemDTO> out = service.getApprovalHistory(ruleId);

        assertEquals(3, out.size());
        assertTrue(out.stream().anyMatch(i -> i.getStatus() == 1));
        assertTrue(out.stream().anyMatch(i -> i.getStatus() == 2));
        assertTrue(out.stream().anyMatch(i -> i.getStatus() == 3));
    }
}