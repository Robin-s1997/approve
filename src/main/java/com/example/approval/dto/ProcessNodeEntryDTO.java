package com.example.approval.dto;

import java.sql.Timestamp;

/**
 * 流程节点条目：用于节点内展示人员、时间、意见等
 */
public class ProcessNodeEntryDTO {
    private String name;
    private Timestamp time;
    private Integer status; // 1待审批（节点2未完成时用），2通过，3驳回
    private String opinion;

    // getter/setter
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Timestamp getTime() { return time; }
    public void setTime(Timestamp time) { this.time = time; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public String getOpinion() { return opinion; }
    public void setOpinion(String opinion) { this.opinion = opinion; }
}