package com.nhom10.splitmate.domain.logic

import com.nhom10.splitmate.domain.model.Category
import com.nhom10.splitmate.domain.model.DebtSuggestion
import com.nhom10.splitmate.domain.model.Expense
import com.nhom10.splitmate.domain.model.Member
import com.nhom10.splitmate.domain.model.Settlement
import com.nhom10.splitmate.domain.model.SettlementStatus
import com.nhom10.splitmate.domain.model.SplitType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DebtSimplifierTest {

    private val an = Member(1, "An")
    private val binh = Member(2, "Bình")
    private val chi = Member(3, "Chi")
    private val dung = Member(4, "Dũng")
    private val members = listOf(an, binh, chi, dung)

    private fun equalExpense(id: Long, payer: Member, amount: Long) = Expense(
        id = id, groupId = 1, payerId = payer.id, title = "e$id", amount = amount,
        category = Category.OTHER, splitType = SplitType.EQUAL, receiptImageUri = null,
        expenseDate = 0, splits = SplitCalculator.calculateEqualSplit(amount, members.map { it.id }),
    )

    /** Ví dụ trong báo cáo: chỉ cần 2 giao dịch để tất toán. */
    @Test
    fun reportExample_twoTransactions() {
        val expenses = listOf(
            equalExpense(1, an, 2_000_000),
            equalExpense(2, binh, 1_200_000),
            equalExpense(3, chi, 800_000),
        )
        val balances = BalanceCalculator.calculateNetBalances(members, expenses, emptyList())
        assertEquals(listOf(1_000_000L, 200_000L, -200_000L, -1_000_000L), balances.map { it.balance })

        val result = DebtSimplifier.simplifyDebts(balances.associate { it.member.id to it.balance })
        assertEquals(
            setOf(DebtSuggestion(dung.id, an.id, 1_000_000), DebtSuggestion(chi.id, binh.id, 200_000)),
            result.toSet()
        )
    }

    @Test
    fun settlementsReduceBalances() {
        val expenses = listOf(equalExpense(1, an, 400_000))
        val settlements = listOf(
            Settlement(1, 1, binh.id, an.id, 100_000, SettlementStatus.COMPLETED, 0),
            Settlement(2, 1, chi.id, an.id, 100_000, SettlementStatus.PENDING, 0),
        )
        val balances = BalanceCalculator.calculateNetBalances(members, expenses, settlements)
            .associate { it.member.id to it.balance }
        assertEquals(200_000L, balances[an.id])
        assertEquals(0L, balances[binh.id])
        assertEquals(-100_000L, balances[chi.id])
    }

    @Test
    fun atMostNMinusOneTransactionsAndBalancesCleared() {
        val balances = mapOf(1L to 500L, 2L to 300L, 3L to -100L, 4L to -250L, 5L to -450L)
        val result = DebtSimplifier.simplifyDebts(balances)
        assertTrue(result.size <= balances.size - 1)
        val net = balances.toMutableMap()
        result.forEach {
            net[it.fromUserId] = net.getValue(it.fromUserId) + it.amount
            net[it.toUserId] = net.getValue(it.toUserId) - it.amount
        }
        assertTrue(net.values.all { it == 0L })
    }

    @Test
    fun allSettled_noTransactions() {
        assertTrue(DebtSimplifier.simplifyDebts(mapOf(1L to 0L, 2L to 0L)).isEmpty())
    }
}
