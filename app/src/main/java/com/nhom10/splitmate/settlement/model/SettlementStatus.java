package com.nhom10.splitmate.settlement.model;

/** Trạng thái giao dịch tất toán. */
public enum SettlementStatus {
    PENDING, COMPLETED;

    public static SettlementStatus fromName(String name) {
        for (SettlementStatus s : values()) if (s.name().equals(name)) return s;
        return COMPLETED;
    }
}
