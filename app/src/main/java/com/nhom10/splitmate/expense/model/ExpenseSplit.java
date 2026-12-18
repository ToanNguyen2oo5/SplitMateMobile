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

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof ExpenseSplit)) return false;
        ExpenseSplit other = (ExpenseSplit) o;
        return userId == other.userId && owedShare == other.owedShare;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(userId) * 31 + Long.hashCode(owedShare);
    }

    @Override
    public String toString() {
        return "ExpenseSplit(" + userId + ", " + owedShare + ")";
    }
}
