package com.nhom10.splitmate.statistics.logic;

import com.nhom10.splitmate.core.util.DateUtils;
import com.nhom10.splitmate.expense.model.Category;
import com.nhom10.splitmate.expense.model.Expense;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Tổng hợp chi tiêu theo danh mục và theo tháng (FR-20, FR-21). */
public final class StatisticsCalculator {
    private StatisticsCalculator() { }

    public static long total(List<Expense> expenses) {
        long total = 0;
        for (Expense e : expenses) total += e.getAmount();
        return total;
    }

    /** Danh mục -> tổng tiền, sắp xếp giảm dần. */
    public static Map<Category, Long> byCategory(List<Expense> expenses) {
        Map<Category, Long> sums = new LinkedHashMap<>();
        for (Expense e : expenses) sums.merge(e.getCategory(), e.getAmount(), Long::sum);
        List<Map.Entry<Category, Long>> entries = new ArrayList<>(sums.entrySet());
        entries.sort((a, b) -> Long.compare(b.getValue(), a.getValue()));
        Map<Category, Long> result = new LinkedHashMap<>();
        for (Map.Entry<Category, Long> e : entries) result.put(e.getKey(), e.getValue());
        return result;
    }

    /** Khóa tháng yyyyMM -> tổng tiền, tháng mới nhất trước. */
    public static Map<Integer, Long> byMonth(List<Expense> expenses) {
        Map<Integer, Long> sums = new TreeMap<>(Collections.reverseOrder());
        for (Expense e : expenses) sums.merge(DateUtils.monthKey(e.getExpenseDate()), e.getAmount(), Long::sum);
        return sums;
    }
}
