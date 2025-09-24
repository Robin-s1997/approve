package com.example.approval.model;

import java.sql.Timestamp;

/**
 * 审批记录表
 * 字段：id(主键), ruleId, status(1/2/3), userId, userName, remark, opinion, createTime, updateTime, creatorFlag(1提交者,2审批者,3上一次审批者)
 */
public class ApprovalRecord {
    private Long id;
    private Long ruleId;
    private Integer status;
    private Long userId;
    private String userName;
    private String remark;
    private String opinion;
    private Timestamp createTime;
    private Timestamp updateTime;
    private Integer creatorFlag;

    // getter/setter
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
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