package com.example.approval.controller;

import com.example.approval.dto.ApprovalHistoryItemDTO;
import com.example.approval.dto.ProcessNodeDTO;
import com.example.approval.service.ApprovalService;
import com.example.approval.dto.SubmitApprovalRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ApprovalController {

    @org.springframework.web.bind.annotation.PostMapping("/api/rules/{ruleId}/approval/approve")
    public void approve(@PathVariable Long ruleId,
                        @org.springframework.web.bind.annotation.RequestParam Long approverUserId,
                        @org.springframework.web.bind.annotation.RequestParam(required = false) String opinion,
                        @org.springframework.web.bind.annotation.RequestParam(required = false) String remark) {
        approvalService.approve(ruleId, approverUserId, opinion, remark);
    }

    @org.springframework.web.bind.annotation.PostMapping("/api/rules/{ruleId}/approval/reject")
    public void reject(@PathVariable Long ruleId,
                       @org.springframework.web.bind.annotation.RequestParam Long approverUserId,
                       @org.springframework.web.bind.annotation.RequestParam(required = false) String opinion,
                       @org.springframework.web.bind.annotation.RequestParam(required = false) String remark) {
        approvalService.reject(ruleId, approverUserId, opinion, remark);
    }
    /**
     * 提交审批
     */
    @org.springframework.web.bind.annotation.PostMapping("/api/rules/{ruleId}/approval/submit")
    public void submit(@PathVariable Long ruleId, @org.springframework.web.bind.annotation.RequestBody SubmitApprovalRequest request) {
        approvalService.submitApproval(ruleId, request);
    }

    private final ApprovalService approvalService;

    public ApprovalController(ApprovalService approvalService) {
        this.approvalService = approvalService;
        }

    /**
     * 查看审批历史记录（按时间降序，仅展示提交/通过/驳回）
     */
    @GetMapping("/api/rules/{ruleId}/approval/history")
    public List<ApprovalHistoryItemDTO> history(@PathVariable Long ruleId) {
        return approvalService.getApprovalHistory(ruleId);
    }

    /**
     * 查看流程节点（提审、审批过程、完成）
     */
    @GetMapping("/api/rules/{ruleId}/approval/process")
    public List<ProcessNodeDTO> process(@PathVariable Long ruleId) {
        return approvalService.getProcessNodes(ruleId);
    }
}