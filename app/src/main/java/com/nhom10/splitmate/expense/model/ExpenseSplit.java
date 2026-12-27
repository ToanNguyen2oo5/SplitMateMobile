package com.nhom10.splitmate.expense.model;

/** Phần tiền (VNĐ) một thành viên phải chịu trong một khoản chi. */
public class ExpenseSplit {
    private final long userId;
    private final long owedShare;

    public ExpenseSplit(long userId, long owedShare) {
        this.userId = userId;
        this.owedShare = owedShare;
    }

    public long getUserId() { return userId; }
    public long getOwedShare() { return owedShare; }
}
