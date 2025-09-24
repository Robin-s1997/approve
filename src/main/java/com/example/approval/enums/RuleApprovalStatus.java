package com.example.approval.enums;

/**
 * 规则表的审批状态：0草稿，1待审批，2通过，3驳回
 */
public enum RuleApprovalStatus {
    DRAFT(0),
    PENDING(1),
    APPROVED(2),
    REJECTED(3);

    private final int code;

    RuleApprovalStatus(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }

    public static RuleApprovalStatus from(Integer code) {
        if (code == null) return null;
        for (RuleApprovalStatus s : values()) {
            if (s.code == code) return s;
        }
        return null;
    }
}