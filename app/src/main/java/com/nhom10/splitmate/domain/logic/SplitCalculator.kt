package com.nhom10.splitmate.domain.logic

import com.nhom10.splitmate.domain.model.ExpenseSplit
import com.nhom10.splitmate.domain.model.SplitType

/**
 * Tính phần tiền mỗi thành viên phải chịu theo kiểu chia.
 * Tiền VNĐ được làm tròn tới [ROUNDING_UNIT]; phần dư do làm tròn được dồn lần lượt
 * cho các thành viên đầu danh sách để tổng phần chia luôn khớp với khoản chi (NFR-08).
 */
object SplitCalculator {
    const val ROUNDING_UNIT = 1L

    sealed class Result {
        data class Success(val splits: List<ExpenseSplit>) : Result()
        data class Error(val message: String) : Result()
    }

    fun calculateEqualSplit(amount: Long, memberIds: List<Long>): List<ExpenseSplit> {
        require(amount > 0) { "Số tiền phải lớn hơn 0" }
        require(memberIds.isNotEmpty()) { "Phải chọn ít nhất một thành viên" }
        return distribute(amount, memberIds.map { it to 1.0 })
    }

    /** [percentages]: userId -> phần trăm (tổng phải bằng 100). */
    fun calculatePercentageSplit(amount: Long, percentages: Map<Long, Double>): Result {
        if (amount <= 0) return Result.Error("Số tiền phải lớn hơn 0")
        val selected = percentages.filterValues { it > 0 }
        if (selected.isEmpty()) return Result.Error("Phải nhập tỷ lệ cho ít nhất một thành viên")
        if (percentages.values.any { it < 0 }) return Result.Error("Tỷ lệ không được âm")
        val total = selected.values.sum()
        if (kotlin.math.abs(total - 100.0) > 0.01) {
            return Result.Error("Tổng tỷ lệ phải bằng 100% (hiện tại ${"%.1f".format(total)}%)")
        }
        return Result.Success(distribute(amount, selected.toList()))
    }

    /** [amounts]: userId -> số tiền cụ thể (tổng phải bằng [amount]). */
    fun calculateCustomSplit(amount: Long, amounts: Map<Long, Long>): Result {
        if (amount <= 0) return Result.Error("Số tiền phải lớn hơn 0")
        if (amounts.values.any { it < 0 }) return Result.Error("Số tiền không được âm")
        val selected = amounts.filterValues { it > 0 }
        if (selected.isEmpty()) return Result.Error("Phải nhập số tiền cho ít nhất một thành viên")
        val total = selected.values.sum()
        if (total != amount) {
            return Result.Error("Tổng phần chia (${total}) phải bằng số tiền khoản chi (${amount})")
        }
        return Result.Success(selected.map { (id, value) -> ExpenseSplit(id, value) })
    }

    fun calculate(
        type: SplitType,
        amount: Long,
        selectedMemberIds: List<Long>,
        percentages: Map<Long, Double>,
        customAmounts: Map<Long, Long>,
    ): Result = when (type) {
        SplitType.EQUAL ->
            if (amount <= 0) Result.Error("Số tiền phải lớn hơn 0")
            else if (selectedMemberIds.isEmpty()) Result.Error("Phải chọn ít nhất một thành viên")
            else Result.Success(calculateEqualSplit(amount, selectedMemberIds))
        SplitType.PERCENTAGE -> calculatePercentageSplit(amount, percentages)
        SplitType.CUSTOM_AMOUNT -> calculateCustomSplit(amount, customAmounts)
    }

    /** Chia [amount] theo trọng số, làm tròn xuống rồi phân bổ phần dư (Largest remainder). */
    private fun distribute(amount: Long, weights: List<Pair<Long, Double>>): List<ExpenseSplit> {
        val totalWeight = weights.sumOf { it.second }
        val units = amount / ROUNDING_UNIT
        val raw = weights.map { (id, w) -> Triple(id, units * w / totalWeight, w) }
        val floors = raw.map { (id, exact, _) -> id to kotlin.math.floor(exact).toLong() }.toMutableList()
        var remainder = units - floors.sumOf { it.second }
        val order = raw.indices.sortedWith(
            compareByDescending<Int> { raw[it].second - kotlin.math.floor(raw[it].second) }.thenBy { it }
        )
        var i = 0
        while (remainder > 0) {
            val idx = order[i % order.size]
            floors[idx] = floors[idx].first to floors[idx].second + 1
            remainder--
            i++
        }
        val splits = floors.map { (id, u) -> ExpenseSplit(id, u * ROUNDING_UNIT) }.toMutableList()
        // Phần lẻ nhỏ hơn ROUNDING_UNIT (nếu có) dồn cho người đầu tiên.
        val diff = amount - splits.sumOf { it.owedShare }
        if (diff != 0L) splits[0] = splits[0].copy(owedShare = splits[0].owedShare + diff)
        return splits
    }
}
