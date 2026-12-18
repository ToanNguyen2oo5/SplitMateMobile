package com.nhom10.splitmate.settlement.logic;

import com.nhom10.splitmate.expense.model.Expense;
import com.nhom10.splitmate.expense.model.ExpenseSplit;
import com.nhom10.splitmate.member.model.Member;
import com.nhom10.splitmate.settlement.model.MemberBalance;
import com.nhom10.splitmate.settlement.model.Settlement;
import com.nhom10.splitmate.settlement.model.SettlementStatus;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Tính số dư ròng của từng thành viên:
 * số dư = (đã trả cho khoản chi) - (phần phải chịu) + (đã trả nợ) - (đã nhận nợ).
 */
public final class BalanceCalculator {
    private BalanceCalculator() { }

    public static List<MemberBalance> calculateNetBalances(List<Member> members, List<Expense> expenses,
                                                           List<Settlement> settlements) {
        Map<Long, Long> paid = new HashMap<>();
        Map<Long, Long> owed = new HashMap<>();
        Map<Long, Long> settled = new HashMap<>();
        for (Expense e : expenses) {
            paid.merge(e.getPayerId(), e.getAmount(), Long::sum);
            for (ExpenseSplit s : e.getSplits()) owed.merge(s.getUserId(), s.getOwedShare(), Long::sum);
        }
        for (Settlement s : settlements) {
            if (s.getStatus() != SettlementStatus.COMPLETED) continue;
            settled.merge(s.getFromUserId(), s.getAmount(), Long::sum);
            settled.merge(s.getToUserId(), -s.getAmount(), Long::sum);
        }
        List<MemberBalance> result = new ArrayList<>();
        for (Member m : members) {
            long p = paid.getOrDefault(m.getId(), 0L);
            long o = owed.getOrDefault(m.getId(), 0L);
            long balance = p - o + settled.getOrDefault(m.getId(), 0L);
            result.add(new MemberBalance(m, p, o, balance));
        }
        return result;
    }

    public static Map<Long, Long> toBalanceMap(List<MemberBalance> balances) {
        Map<Long, Long> map = new LinkedHashMap<>();
        for (MemberBalance b : balances) map.put(b.getMember().getId(), b.getBalance());
        return map;
    }

    public static long balanceOf(List<MemberBalance> balances, long userId) {
        for (MemberBalance b : balances) if (b.getMember().getId() == userId) return b.getBalance();
        return 0;
    }
}
