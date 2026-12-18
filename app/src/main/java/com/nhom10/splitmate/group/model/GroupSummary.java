package com.nhom10.splitmate.group.model;

/** Thông tin tổng quan một nhóm để hiển thị trên màn hình danh sách nhóm. */
public class GroupSummary {
    private final Group group;
    private final int memberCount;
    private final long totalSpent;
    private final long myBalance;

    public GroupSummary(Group group, int memberCount, long totalSpent, long myBalance) {
        this.group = group;
        this.memberCount = memberCount;
        this.totalSpent = totalSpent;
        this.myBalance = myBalance;
    }

    public Group getGroup() { return group; }
    public int getMemberCount() { return memberCount; }
    public long getTotalSpent() { return totalSpent; }
    public long getMyBalance() { return myBalance; }
}
