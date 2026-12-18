package com.nhom10.splitmate.statistics.logic;

import static org.junit.Assert.assertEquals;

import com.nhom10.splitmate.expense.model.Category;
import com.nhom10.splitmate.expense.model.Expense;
import com.nhom10.splitmate.expense.model.ExpenseSplit;
import com.nhom10.splitmate.expense.model.SplitType;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class StatisticsCalculatorTest {

    private static long date(int year, int month) {
        Calendar c = Calendar.getInstance();
        c.set(year, month - 1, 15, 12, 0, 0);
        return c.getTimeInMillis();
    }

    private static Expense expense(long amount, Category category, long date) {
        return new Expense(0, 1, 1, "x", amount, category, SplitType.EQUAL, null, date,
                Collections.singletonList(new ExpenseSplit(1, amount)));
    }

    @Test
    public void groupsByCategoryDescendingAndByMonthNewestFirst() {
        List<Expense> expenses = Arrays.asList(
                expense(100, Category.FOOD, date(2026, 11)),
                expense(500, Category.ACCOMMODATION, date(2026, 12)),
                expense(200, Category.FOOD, date(2026, 12)));
        assertEquals(800, StatisticsCalculator.total(expenses));

        Map<Category, Long> byCategory = StatisticsCalculator.byCategory(expenses);
        assertEquals(Arrays.asList(Category.ACCOMMODATION, Category.FOOD), new ArrayList<>(byCategory.keySet()));
        assertEquals(300L, (long) byCategory.get(Category.FOOD));

        Map<Integer, Long> byMonth = StatisticsCalculator.byMonth(expenses);
        assertEquals(Arrays.asList(202612, 202611), new ArrayList<>(byMonth.keySet()));
        assertEquals(700L, (long) byMonth.get(202612));
    }
}
