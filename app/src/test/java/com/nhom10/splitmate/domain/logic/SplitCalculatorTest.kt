package com.nhom10.splitmate.domain.logic

import com.nhom10.splitmate.domain.model.SplitType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SplitCalculatorTest {

    @Test
    fun equalSplit_divisibleAmount() {
        val splits = SplitCalculator.calculateEqualSplit(300_000, listOf(1, 2, 3))
        assertEquals(listOf(100_000L, 100_000L, 100_000L), splits.map { it.owedShare })
    }

    @Test
    fun equalSplit_roundingRemainderKeepsTotal() {
        val splits = SplitCalculator.calculateEqualSplit(100_000, listOf(1, 2, 3))
        assertEquals(100_000L, splits.sumOf { it.owedShare })
        assertEquals(listOf(33_334L, 33_333L, 33_333L), splits.map { it.owedShare })
    }

    @Test
    fun percentageSplit_valid() {
        val result = SplitCalculator.calculatePercentageSplit(1_000_000, mapOf(1L to 50.0, 2L to 30.0, 3L to 20.0))
        result as SplitCalculator.Result.Success
        assertEquals(listOf(500_000L, 300_000L, 200_000L), result.splits.map { it.owedShare })
    }

    @Test
    fun percentageSplit_thirdsKeepTotal() {
        val third = 100.0 / 3
        val result = SplitCalculator.calculatePercentageSplit(100_000, mapOf(1L to third, 2L to third, 3L to third))
        result as SplitCalculator.Result.Success
        assertEquals(100_000L, result.splits.sumOf { it.owedShare })
    }

    @Test
    fun percentageSplit_notHundredIsError() {
        val result = SplitCalculator.calculatePercentageSplit(1_000, mapOf(1L to 50.0, 2L to 40.0))
        assertTrue(result is SplitCalculator.Result.Error)
    }

    @Test
    fun customSplit_mustMatchTotal() {
        assertTrue(
            SplitCalculator.calculateCustomSplit(1_000, mapOf(1L to 600L, 2L to 300L)) is SplitCalculator.Result.Error
        )
        val ok = SplitCalculator.calculateCustomSplit(1_000, mapOf(1L to 700L, 2L to 300L, 3L to 0L))
        ok as SplitCalculator.Result.Success
        assertEquals(2, ok.splits.size)
    }

    @Test
    fun calculate_rejectsZeroAmount() {
        val r = SplitCalculator.calculate(SplitType.EQUAL, 0, listOf(1L), emptyMap(), emptyMap())
        assertTrue(r is SplitCalculator.Result.Error)
    }
}
