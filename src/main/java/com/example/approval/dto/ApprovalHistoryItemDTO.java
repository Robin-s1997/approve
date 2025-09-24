package com.example.approval.dto;

import java.sql.Timestamp;

/**
 * 审批历史记录 DTO
 */
public class ApprovalHistoryItemDTO {
    private Long recordId;
    private Long ruleId;
    private Integer status; // 1待审批(提交记录), 2通过, 3驳回
    private Long userId;
    private String userName;
    private String remark;
    private String opinion;
    private Timestamp createTime;
    private Timestamp updateTime;
    private Integer creatorFlag; // 1提交者,2审批者

    // getter/setter
    public Long getRecordId() { return recordId; }
    public void setRecordId(Long recordId) { this.recordId = recordId; }
    public Long getRuleId() { return ruleId; }
    public void setRuleId(Long ruleId) { this.ruleId = ruleId; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public String getOpinion() { return opinion; }
    public void setOpinion(String opinion) { this.opinion = opinion; }
    public Timestamp getCreateTime() { return createTime; }
    public void setCreateTime(Timestamp createTime) { this.createTime = createTime; }
    public Timestamp getUpdateTime() { return updateTime; }
    public void setUpdateTime(Timestamp updateTime) { this.updateTime = updateTime; }
    public Integer getCreatorFlag() { return creatorFlag; }
    public void setCreatorFlag(Integer creatorFlag) { this.creatorFlag = creatorFlag; }
}