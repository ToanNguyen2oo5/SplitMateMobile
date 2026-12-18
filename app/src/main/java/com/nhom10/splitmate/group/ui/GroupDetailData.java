package com.nhom10.splitmate.group.ui;

import com.nhom10.splitmate.expense.model.Expense;
import com.nhom10.splitmate.group.model.Group;
import com.nhom10.splitmate.member.model.Member;
import com.nhom10.splitmate.settlement.model.MemberBalance;

import java.util.List;

/** Toàn bộ dữ liệu của một nhóm, dùng chung cho ba tab Khoản chi / Số dư / Thống kê. */
public class GroupDetailData {
    public final Group group;
    public final List<Member> members;
    public final List<Expense> expenses;
    public final List<MemberBalance> balances;
    public final long myId;

    public GroupDetailData(Group group, List<Member> members, List<Expense> expenses,
                           List<MemberBalance> balances, long myId) {
        this.group = group;
        this.members = members;
        this.expenses = expenses;
        this.balances = balances;
        this.myId = myId;
    }

    public String memberName(long id) {
        for (Member m : members) if (m.getId() == id) return m.getName();
        return "?";
    }

    public long totalSpent() {
        long total = 0;
        for (Expense e : expenses) total += e.getAmount();
        return total;
    }
}
