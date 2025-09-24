package com.example.approval.model;

import java.sql.Timestamp;

/**
 * 规则表
 * 字段示例：id, approval_status(0/1/2/3), approval_time, ...（其他业务字段可扩展）
 */
public class Rule {
    private Long id;
    private Integer approvalStatus;
    private Timestamp approvalTime;

    // getter/setter
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Integer getApprovalStatus() { return approvalStatus; }
    public void setApprovalStatus(Integer approvalStatus) { this.approvalStatus = approvalStatus; }
    public Timestamp getApprovalTime() { return approvalTime; }
    public void setApprovalTime(Timestamp approvalTime) { this.approvalTime = approvalTime; }
}