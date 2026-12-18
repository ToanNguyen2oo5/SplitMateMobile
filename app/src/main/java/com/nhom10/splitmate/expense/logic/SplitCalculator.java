package com.nhom10.splitmate.expense.logic;

import com.nhom10.splitmate.expense.model.ExpenseSplit;
import com.nhom10.splitmate.expense.model.SplitType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Tính phần tiền mỗi thành viên phải chịu theo kiểu chia.
 * Tiền VNĐ được làm tròn tới ROUNDING_UNIT; phần dư do làm tròn được phân bổ cho những người
 * có phần lẻ lớn nhất để tổng phần chia luôn khớp với khoản chi (NFR-08).
 * Lớp Java thuần, không phụ thuộc Android nên dễ viết Unit Test.
 */
public final class SplitCalculator {
    public static final long ROUNDING_UNIT = 1L;
    private static final double PERCENT_TOLERANCE = 0.01;

    private SplitCalculator() { }

    public static SplitResult calculate(SplitType type, long amount, List<Long> selectedMemberIds,
                                        Map<Long, Double> percentages, Map<Long, Long> customAmounts) {
        switch (type) {
            case PERCENTAGE:
                return calculatePercentageSplit(amount, percentages);
            case CUSTOM_AMOUNT:
                return calculateCustomSplit(amount, customAmounts);
            case EQUAL:
            default:
                return calculateEqualSplit(amount, selectedMemberIds);
        }
    }

    public static SplitResult calculateEqualSplit(long amount, List<Long> memberIds) {
        if (amount <= 0) return SplitResult.error(SplitResult.Error.INVALID_AMOUNT);
        if (memberIds == null || memberIds.isEmpty()) return SplitResult.error(SplitResult.Error.NO_MEMBER);
        Map<Long, Double> weights = new LinkedHashMap<>();
        for (Long id : memberIds) weights.put(id, 1.0);
        return SplitResult.success(distribute(amount, weights));
    }

    /** percentages: userId -> phần trăm (tổng phải bằng 100). Bỏ qua người có tỷ lệ 0. */
    public static SplitResult calculatePercentageSplit(long amount, Map<Long, Double> percentages) {
        if (amount <= 0) return SplitResult.error(SplitResult.Error.INVALID_AMOUNT);
        Map<Long, Double> selected = new LinkedHashMap<>();
        double total = 0;
        for (Map.Entry<Long, Double> e : percentages.entrySet()) {
            double v = e.getValue() == null ? 0 : e.getValue();
            if (v < 0) return SplitResult.error(SplitResult.Error.NEGATIVE_VALUE);
            if (v > 0) {
                selected.put(e.getKey(), v);
                total += v;
            }
        }
        if (selected.isEmpty()) return SplitResult.error(SplitResult.Error.NO_MEMBER);
        if (Math.abs(total - 100.0) > PERCENT_TOLERANCE) return SplitResult.error(SplitResult.Error.PERCENT_NOT_100);
        return SplitResult.success(distribute(amount, selected));
    }

    /** amounts: userId -> số tiền cụ thể (tổng phải bằng amount). Bỏ qua người nhập 0. */
    public static SplitResult calculateCustomSplit(long amount, Map<Long, Long> amounts) {
        if (amount <= 0) return SplitResult.error(SplitResult.Error.INVALID_AMOUNT);
        List<ExpenseSplit> splits = new ArrayList<>();
        long total = 0;
        for (Map.Entry<Long, Long> e : amounts.entrySet()) {
            long v = e.getValue() == null ? 0 : e.getValue();
            if (v < 0) return SplitResult.error(SplitResult.Error.NEGATIVE_VALUE);
            if (v > 0) {
                splits.add(new ExpenseSplit(e.getKey(), v));
                total += v;
            }
        }
        if (splits.isEmpty()) return SplitResult.error(SplitResult.Error.NO_MEMBER);
        if (total != amount) return SplitResult.error(SplitResult.Error.TOTAL_MISMATCH);
        return SplitResult.success(splits);
    }

    /** Chia theo trọng số, làm tròn xuống rồi phân bổ phần dư (phương pháp Largest Remainder). */
    private static List<ExpenseSplit> distribute(long amount, Map<Long, Double> weights) {
        double totalWeight = 0;
        for (double w : weights.values()) totalWeight += w;
        long units = amount / ROUNDING_UNIT;

        List<Long> ids = new ArrayList<>(weights.keySet());
        long[] floors = new long[ids.size()];
        double[] fractions = new double[ids.size()];
        long allocated = 0;
        for (int i = 0; i < ids.size(); i++) {
            double exact = units * weights.get(ids.get(i)) / totalWeight;
            floors[i] = (long) Math.floor(exact);
            fractions[i] = exact - floors[i];
            allocated += floors[i];
        }

        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < ids.size(); i++) order.add(i);
        Collections.sort(order, (a, b) -> {
            int cmp = Double.compare(fractions[b], fractions[a]);
            return cmp != 0 ? cmp : Integer.compare(a, b);
        });
        long remainder = units - allocated;
        for (int k = 0; remainder > 0; k++, remainder--) floors[order.get(k % order.size())]++;

        List<ExpenseSplit> result = new ArrayList<>();
        long sum = 0;
        for (int i = 0; i < ids.size(); i++) {
            long share = floors[i] * ROUNDING_UNIT;
            result.add(new ExpenseSplit(ids.get(i), share));
            sum += share;
        }
        // Phần lẻ nhỏ hơn ROUNDING_UNIT (nếu có) dồn cho người đầu tiên.
        long diff = amount - sum;
        if (diff != 0) {
            ExpenseSplit first = result.get(0);
            result.set(0, new ExpenseSplit(first.getUserId(), first.getOwedShare() + diff));
        }
        return result;
    }
}
