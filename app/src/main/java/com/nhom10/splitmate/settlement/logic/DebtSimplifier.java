package com.nhom10.splitmate.settlement.logic;

import com.nhom10.splitmate.settlement.model.DebtSuggestion;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Thuật toán tối giản công nợ (tham lam): ghép người nợ nhiều nhất với người được nhận
 * nhiều nhất cho đến khi mọi số dư về 0. Số giao dịch tối đa là n - 1.
 */
public final class DebtSimplifier {
    private DebtSimplifier() { }

    /** balances: userId -> số dư ròng (dương = được nhận, âm = phải trả). */
    public static List<DebtSuggestion> simplifyDebts(Map<Long, Long> balances) {
        List<long[]> creditors = new ArrayList<>(); // {userId, amount}
        List<long[]> debtors = new ArrayList<>();
        for (Map.Entry<Long, Long> e : balances.entrySet()) {
            long v = e.getValue();
            if (v > 0) creditors.add(new long[]{e.getKey(), v});
            else if (v < 0) debtors.add(new long[]{e.getKey(), -v});
        }
        creditors.sort((a, b) -> Long.compare(b[1], a[1]));
        debtors.sort((a, b) -> Long.compare(b[1], a[1]));

        List<DebtSuggestion> result = new ArrayList<>();
        int ci = 0;
        int di = 0;
        while (ci < creditors.size() && di < debtors.size()) {
            long[] creditor = creditors.get(ci);
            long[] debtor = debtors.get(di);
            long pay = Math.min(creditor[1], debtor[1]);
            if (pay > 0) result.add(new DebtSuggestion(debtor[0], creditor[0], pay));
            creditor[1] -= pay;
            debtor[1] -= pay;
            if (creditor[1] == 0) ci++;
            if (debtor[1] == 0) di++;
        }
        return result;
    }
}
