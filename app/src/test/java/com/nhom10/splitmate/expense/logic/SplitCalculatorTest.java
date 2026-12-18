package com.nhom10.splitmate.expense.logic;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.nhom10.splitmate.expense.model.ExpenseSplit;
import com.nhom10.splitmate.expense.model.SplitType;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SplitCalculatorTest {

    private static List<Long> shares(SplitResult r) {
        List<Long> list = new ArrayList<>();
        for (ExpenseSplit s : r.getSplits()) list.add(s.getOwedShare());
        return list;
    }

    @Test
    public void equalSplit_divisibleAmount() {
        SplitResult r = SplitCalculator.calculateEqualSplit(300_000, Arrays.asList(1L, 2L, 3L));
        assertTrue(r.isSuccess());
        assertEquals(Arrays.asList(100_000L, 100_000L, 100_000L), shares(r));
    }

    @Test
    public void equalSplit_roundingRemainderKeepsTotal() {
        SplitResult r = SplitCalculator.calculateEqualSplit(100_000, Arrays.asList(1L, 2L, 3L));
        assertEquals(100_000L, r.getTotal());
        assertEquals(Arrays.asList(33_334L, 33_333L, 33_333L), shares(r));
    }

    @Test
    public void percentageSplit_valid() {
        Map<Long, Double> p = new LinkedHashMap<>();
        p.put(1L, 50.0);
        p.put(2L, 30.0);
        p.put(3L, 20.0);
        SplitResult r = SplitCalculator.calculatePercentageSplit(1_000_000, p);
        assertTrue(r.isSuccess());
        assertEquals(Arrays.asList(500_000L, 300_000L, 200_000L), shares(r));
    }

    @Test
    public void percentageSplit_thirdsKeepTotal() {
        Map<Long, Double> p = new LinkedHashMap<>();
        for (long id = 1; id <= 3; id++) p.put(id, 100.0 / 3);
        SplitResult r = SplitCalculator.calculatePercentageSplit(100_000, p);
        assertTrue(r.isSuccess());
        assertEquals(100_000L, r.getTotal());
    }

    @Test
    public void percentageSplit_notHundredIsError() {
        Map<Long, Double> p = new LinkedHashMap<>();
        p.put(1L, 50.0);
        p.put(2L, 40.0);
        SplitResult r = SplitCalculator.calculatePercentageSplit(1_000, p);
        assertFalse(r.isSuccess());
        assertEquals(SplitResult.Error.PERCENT_NOT_100, r.getError());
    }

    @Test
    public void customSplit_mustMatchTotal() {
        Map<Long, Long> wrong = new LinkedHashMap<>();
        wrong.put(1L, 600L);
        wrong.put(2L, 300L);
        assertEquals(SplitResult.Error.TOTAL_MISMATCH, SplitCalculator.calculateCustomSplit(1_000, wrong).getError());

        Map<Long, Long> ok = new LinkedHashMap<>();
        ok.put(1L, 700L);
        ok.put(2L, 300L);
        ok.put(3L, 0L);
        SplitResult r = SplitCalculator.calculateCustomSplit(1_000, ok);
        assertTrue(r.isSuccess());
        assertEquals(2, r.getSplits().size());
    }

    @Test
    public void calculate_rejectsZeroAmountAndNoMember() {
        assertEquals(SplitResult.Error.INVALID_AMOUNT, SplitCalculator.calculate(SplitType.EQUAL, 0,
                Collections.singletonList(1L), Collections.emptyMap(), Collections.emptyMap()).getError());
        assertEquals(SplitResult.Error.NO_MEMBER, SplitCalculator.calculate(SplitType.EQUAL, 1_000,
                Collections.emptyList(), Collections.emptyMap(), Collections.emptyMap()).getError());
    }
}
