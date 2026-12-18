package com.nhom10.splitmate.settlement.model;

import java.util.Objects;

/** Đề xuất một giao dịch chuyển tiền sau khi tối giản công nợ. */
public class DebtSuggestion {
    private final long fromUserId;
    private final long toUserId;
    private final long amount;

    public DebtSuggestion(long fromUserId, long toUserId, long amount) {
        this.fromUserId = fromUserId;
        this.toUserId = toUserId;
        this.amount = amount;
    }

    public long getFromUserId() { return fromUserId; }
    public long getToUserId() { return toUserId; }
    public long getAmount() { return amount; }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof DebtSuggestion)) return false;
        DebtSuggestion d = (DebtSuggestion) o;
        return fromUserId == d.fromUserId && toUserId == d.toUserId && amount == d.amount;
    }

    @Override
    public int hashCode() {
        return Objects.hash(fromUserId, toUserId, amount);
    }

    @Override
    public String toString() {
        return fromUserId + " -> " + toUserId + ": " + amount;
    }
}
