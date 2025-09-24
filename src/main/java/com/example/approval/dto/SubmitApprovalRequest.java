package com.example.approval.dto;

import java.util.List;

/**
 * 提交审批请求载体
 */
public class SubmitApprovalRequest {
    // 提交者信息（可从登录上下文获取，若由前端传则保留）
    private Long submitterUserId;
    private String submitterUserName;
    private String remark;   // 可选，提交备注
    private String opinion;  // 可选，提交意见

    /**
     * 审批人列表
     */
    private List<Approver> approvers;

    public static class Approver {
        private Long userId;
        private String userName;

        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
        public String getUserName() { return userName; }
        public void setUserName(String userName) { this.userName = userName; }
    }

    public Long getSubmitterUserId() { return submitterUserId; }
    public void setSubmitterUserId(Long submitterUserId) { this.submitterUserId = submitterUserId; }
    public String getSubmitterUserName() { return submitterUserName; }
    public void setSubmitterUserName(String submitterUserName) { this.submitterUserName = submitterUserName; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public String getOpinion() { return opinion; }
    public void setOpinion(String opinion) { this.opinion = opinion; }
    public List<Approver> getApprovers() { return approvers; }
    public void setApprovers(List<Approver> approvers) { this.approvers = approvers; }
}