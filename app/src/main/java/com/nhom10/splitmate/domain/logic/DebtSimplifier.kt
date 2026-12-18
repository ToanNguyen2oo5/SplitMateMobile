package com.nhom10.splitmate.domain.logic

import com.nhom10.splitmate.domain.model.DebtSuggestion

/**
 * Thuật toán tối giản công nợ (tham lam): ghép người nợ nhiều nhất với người được nhận
 * nhiều nhất cho đến khi mọi số dư về 0. Số giao dịch tối đa là n - 1.
 */
object DebtSimplifier {
    /** [balances]: userId -> số dư ròng (dương = được nhận, âm = phải trả). */
    fun simplifyDebts(balances: Map<Long, Long>): List<DebtSuggestion> {
        val creditors = balances.filterValues { it > 0 }
            .map { it.key to it.value }.sortedByDescending { it.second }.toMutableList()
        val debtors = balances.filterValues { it < 0 }
            .map { it.key to -it.value }.sortedByDescending { it.second }.toMutableList()
        val result = mutableListOf<DebtSuggestion>()
        var ci = 0
        var di = 0
        while (ci < creditors.size && di < debtors.size) {
            val (cId, cAmt) = creditors[ci]
            val (dId, dAmt) = debtors[di]
            val pay = minOf(cAmt, dAmt)
            if (pay > 0) result += DebtSuggestion(fromUserId = dId, toUserId = cId, amount = pay)
            creditors[ci] = cId to cAmt - pay
            debtors[di] = dId to dAmt - pay
            if (creditors[ci].second == 0L) ci++
            if (debtors[di].second == 0L) di++
        }
        return result
    }
}
