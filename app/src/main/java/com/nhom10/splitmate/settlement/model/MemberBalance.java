package com.nhom10.splitmate.settlement.model;

import com.nhom10.splitmate.member.model.Member;

/** Số dư của một thành viên: dương = được nhận, âm = phải trả. */
public class MemberBalance {
    private final Member member;
    private final long paid;
    private final long owed;
    private final long balance;

    public MemberBalance(Member member, long paid, long owed, long balance) {
        this.member = member;
        this.paid = paid;
        this.owed = owed;
        this.balance = balance;
    }

    public Member getMember() { return member; }
    public long getPaid() { return paid; }
    public long getOwed() { return owed; }
    public long getBalance() { return balance; }
}
