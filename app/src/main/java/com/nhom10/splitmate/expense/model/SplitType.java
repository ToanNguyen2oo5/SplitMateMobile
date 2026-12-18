package com.nhom10.splitmate.expense.model;

/** Kiểu chia khoản chi: chia đều, theo phần trăm, theo số tiền cụ thể. */
public enum SplitType {
    EQUAL, PERCENTAGE, CUSTOM_AMOUNT;

    public static SplitType fromName(String name) {
        for (SplitType t : values()) if (t.name().equals(name)) return t;
        return EQUAL;
    }
}
