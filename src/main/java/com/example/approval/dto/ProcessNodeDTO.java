package com.example.approval.dto;

import java.util.List;

/**
 * 流程节点 DTO
 */
public class ProcessNodeDTO {
    private Integer nodeId;      // 1提审 2审批过程 3完成
    private String title;        // 节点名称
    private String statusText;   // 状态文案（已提交/审批中/已通过/已驳回/未完成）
    private String color;        // 颜色：默认灰色；通过=blue；驳回=red
    private List<ProcessNodeEntryDTO> entries; // 节点内条目

    // getter/setter
    public Integer getNodeId() { return nodeId; }
    public void setNodeId(Integer nodeId) { this.nodeId = nodeId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getStatusText() { return statusText; }
    public void setStatusText(String statusText) { this.statusText = statusText; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    public List<ProcessNodeEntryDTO> getEntries() { return entries; }
    public void setEntries(List<ProcessNodeEntryDTO> entries) { this.entries = entries; }
}