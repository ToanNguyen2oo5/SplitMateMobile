package com.nhom10.splitmate.settlement.logic;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.nhom10.splitmate.expense.logic.SplitCalculator;
import com.nhom10.splitmate.expense.model.Category;
import com.nhom10.splitmate.expense.model.Expense;
import com.nhom10.splitmate.expense.model.SplitType;
import com.nhom10.splitmate.member.model.Member;
import com.nhom10.splitmate.settlement.model.DebtSuggestion;
import com.nhom10.splitmate.settlement.model.MemberBalance;
import com.nhom10.splitmate.settlement.model.Settlement;
import com.nhom10.splitmate.settlement.model.SettlementStatus;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DebtSimplifierTest {
    private final Member an = new Member(1, "An", null);
    private final Member binh = new Member(2, "Bình", null);
    private final Member chi = new Member(3, "Chi", null);
    private final Member dung = new Member(4, "Dũng", null);
    private final List<Member> members = Arrays.asList(an, binh, chi, dung);

    private Expense equalExpense(long id, Member payer, long amount) {
        List<Long> ids = new ArrayList<>();
        for (Member m : members) ids.add(m.getId());
        return new Expense(id, 1, payer.getId(), "e" + id, amount, Category.OTHER, SplitType.EQUAL, null, 0,
                SplitCalculator.calculateEqualSplit(amount, ids).getSplits());
    }

    /** Ví dụ trong báo cáo: chỉ cần 2 giao dịch để tất toán. */
    @Test
    public void reportExample_twoTransactions() {
        List<Expense> expenses = Arrays.asList(
                equalExpense(1, an, 2_000_000),
                equalExpense(2, binh, 1_200_000),
                equalExpense(3, chi, 800_000));
        List<MemberBalance> balances = BalanceCalculator.calculateNetBalances(members, expenses, Collections.emptyList());
        List<Long> values = new ArrayList<>();
        for (MemberBalance b : balances) values.add(b.getBalance());
        assertEquals(Arrays.asList(1_000_000L, 200_000L, -200_000L, -1_000_000L), values);

        List<DebtSuggestion> result = DebtSimplifier.simplifyDebts(BalanceCalculator.toBalanceMap(balances));
        assertEquals(new HashSet<>(Arrays.asList(
                new DebtSuggestion(dung.getId(), an.getId(), 1_000_000),
                new DebtSuggestion(chi.getId(), binh.getId(), 200_000))), new HashSet<>(result));
    }

    @Test
    public void completedSettlementsReduceBalances() {
        List<Expense> expenses = Collections.singletonList(equalExpense(1, an, 400_000));
        List<Settlement> settlements = Arrays.asList(
                new Settlement(1, 1, binh.getId(), an.getId(), 100_000, SettlementStatus.COMPLETED, 0),
                new Settlement(2, 1, chi.getId(), an.getId(), 100_000, SettlementStatus.PENDING, 0));
        Map<Long, Long> b = BalanceCalculator.toBalanceMap(
                BalanceCalculator.calculateNetBalances(members, expenses, settlements));
        assertEquals(200_000L, (long) b.get(an.getId()));
        assertEquals(0L, (long) b.get(binh.getId()));
        assertEquals(-100_000L, (long) b.get(chi.getId()));
    }

    @Test
    public void atMostNMinusOneTransactionsAndBalancesCleared() {
        Map<Long, Long> balances = new LinkedHashMap<>();
        balances.put(1L, 500L);
        balances.put(2L, 300L);
        balances.put(3L, -100L);
        balances.put(4L, -250L);
        balances.put(5L, -450L);
        List<DebtSuggestion> result = DebtSimplifier.simplifyDebts(balances);
        assertTrue(result.size() <= balances.size() - 1);
        Map<Long, Long> net = new LinkedHashMap<>(balances);
        for (DebtSuggestion d : result) {
            net.merge(d.getFromUserId(), d.getAmount(), Long::sum);
            net.merge(d.getToUserId(), -d.getAmount(), Long::sum);
        }
        for (long v : net.values()) assertEquals(0L, v);
    }

    @Test
    public void allSettled_noTransactions() {
        Map<Long, Long> balances = new LinkedHashMap<>();
        balances.put(1L, 0L);
        balances.put(2L, 0L);
        assertTrue(DebtSimplifier.simplifyDebts(balances).isEmpty());
    }
}
