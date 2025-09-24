package com.example.approval.enums;

/**
 * 审批记录的状态：1待审批，2通过，3驳回
 */
public enum RecordApprovalStatus {
    PENDING(1),
    APPROVED(2),
    REJECTED(3);

    private final int code;

    RecordApprovalStatus(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }

    public static RecordApprovalStatus from(Integer code) {
        if (code == null) return null;
        for (RecordApprovalStatus s : values()) {
            if (s.code == code) return s;
        }
        return null;
    }
}