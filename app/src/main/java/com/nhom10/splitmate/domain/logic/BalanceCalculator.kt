package com.nhom10.splitmate.domain.logic

import com.nhom10.splitmate.domain.model.Expense
import com.nhom10.splitmate.domain.model.Member
import com.nhom10.splitmate.domain.model.MemberBalance
import com.nhom10.splitmate.domain.model.Settlement
import com.nhom10.splitmate.domain.model.SettlementStatus

/**
 * Tính số dư ròng của từng thành viên:
 * balance = (đã trả cho khoản chi) - (phần phải chịu) + (đã trả nợ) - (đã nhận nợ).
 */
object BalanceCalculator {
    fun calculateNetBalances(
        members: List<Member>,
        expenses: List<Expense>,
        settlements: List<Settlement>,
    ): List<MemberBalance> {
        val paid = HashMap<Long, Long>()
        val owed = HashMap<Long, Long>()
        val settle = HashMap<Long, Long>()
        expenses.forEach { e ->
            paid.merge(e.payerId, e.amount, Long::plus)
            e.splits.forEach { s -> owed.merge(s.userId, s.owedShare, Long::plus) }
        }
        settlements.filter { it.status == SettlementStatus.COMPLETED }.forEach { s ->
            settle.merge(s.fromUserId, s.amount, Long::plus)
            settle.merge(s.toUserId, -s.amount, Long::plus)
        }
        return members.map { m ->
            val p = paid[m.id] ?: 0L
            val o = owed[m.id] ?: 0L
            MemberBalance(m, p, o, p - o + (settle[m.id] ?: 0L))
        }
    }
}
