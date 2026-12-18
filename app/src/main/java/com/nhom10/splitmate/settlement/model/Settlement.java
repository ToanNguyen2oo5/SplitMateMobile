package com.nhom10.splitmate.settlement.model;

/** Giao dịch tất toán công nợ (bảng settlements): fromUser đã trả toUser. */
public class Settlement {
    private final long id;
    private final long groupId;
    private final long fromUserId;
    private final long toUserId;
    private final long amount;
    private final SettlementStatus status;
    private final long settledAt;

    public Settlement(long id, long groupId, long fromUserId, long toUserId, long amount,
                      SettlementStatus status, long settledAt) {
        this.id = id;
        this.groupId = groupId;
        this.fromUserId = fromUserId;
        this.toUserId = toUserId;
        this.amount = amount;
        this.status = status;
        this.settledAt = settledAt;
    }

    public long getId() { return id; }
    public long getGroupId() { return groupId; }
    public long getFromUserId() { return fromUserId; }
    public long getToUserId() { return toUserId; }
    public long getAmount() { return amount; }
    public SettlementStatus getStatus() { return status; }
    public long getSettledAt() { return settledAt; }
}
