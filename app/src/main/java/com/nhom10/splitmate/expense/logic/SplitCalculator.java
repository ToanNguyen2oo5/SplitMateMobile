package com.nhom10.splitmate.expense.logic;

import com.nhom10.splitmate.expense.model.ExpenseSplit;
import com.nhom10.splitmate.expense.model.SplitType;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Tính phần tiền mỗi thành viên phải chịu theo kiểu chia. Tổng các phần luôn khớp với khoản chi (NFR-08).
 * Lớp Java thuần, không phụ thuộc Android nên dễ viết Unit Test.
 */
public final class SplitCalculator {
    /** Cho phép tổng phần trăm lệch rất nhỏ do làm tròn, ví dụ 33,33 + 33,33 + 33,34. */
    private static final double PERCENT_TOLERANCE = 0.01;

    private SplitCalculator() { }

    public static SplitResult calculate(SplitType type, long amount, List<Long> selectedMemberIds,
                                        Map<Long, Double> percentages, Map<Long, Long> customAmounts) {
        return switch (type) {
            case EQUAL -> calculateEqualSplit(amount, selectedMemberIds);
            case PERCENTAGE -> calculatePercentageSplit(amount, percentages);
            case CUSTOM_AMOUNT -> calculateCustomSplit(amount, customAmounts);
        };
    }

    /** Chia đều: mọi người có trọng số bằng nhau. */
    public static SplitResult calculateEqualSplit(long amount, List<Long> memberIds) {
        if (amount <= 0) return SplitResult.error(SplitResult.Error.INVALID_AMOUNT);
        if (memberIds.isEmpty()) return SplitResult.error(SplitResult.Error.NO_MEMBER);

        Map<Long, Double> weights = new LinkedHashMap<>();
        for (Long id : memberIds) weights.put(id, 1.0);
        return SplitResult.success(distribute(amount, weights));
    }

    /** percentages: userId -> phần trăm (tổng phải bằng 100). Bỏ qua người có tỷ lệ 0. */
    public static SplitResult calculatePercentageSplit(long amount, Map<Long, Double> percentages) {
        if (amount <= 0) return SplitResult.error(SplitResult.Error.INVALID_AMOUNT);

        Map<Long, Double> weights = new LinkedHashMap<>();
        double total = 0;
        for (Map.Entry<Long, Double> entry : percentages.entrySet()) {
            double percent = entry.getValue();
            if (percent < 0) return SplitResult.error(SplitResult.Error.NEGATIVE_VALUE);
            if (percent > 0) weights.put(entry.getKey(), percent);
            total += percent;
        }
        if (weights.isEmpty()) return SplitResult.error(SplitResult.Error.NO_MEMBER);
        if (Math.abs(total - 100) > PERCENT_TOLERANCE) return SplitResult.error(SplitResult.Error.PERCENT_NOT_100);
        return SplitResult.success(distribute(amount, weights));
    }

    /** amounts: userId -> số tiền cụ thể (tổng phải bằng amount). Bỏ qua người nhập 0. */
    public static SplitResult calculateCustomSplit(long amount, Map<Long, Long> amounts) {
        if (amount <= 0) return SplitResult.error(SplitResult.Error.INVALID_AMOUNT);

        List<ExpenseSplit> splits = new ArrayList<>();
        long total = 0;
        for (Map.Entry<Long, Long> entry : amounts.entrySet()) {
            long share = entry.getValue();
            if (share < 0) return SplitResult.error(SplitResult.Error.NEGATIVE_VALUE);
            if (share > 0) splits.add(new ExpenseSplit(entry.getKey(), share));
            total += share;
        }
        if (splits.isEmpty()) return SplitResult.error(SplitResult.Error.NO_MEMBER);
        if (total != amount) return SplitResult.error(SplitResult.Error.TOTAL_MISMATCH);
        return SplitResult.success(splits);
    }

    /**
     * Chia tiền theo trọng số:
     * 1. Tính phần chính xác của từng người rồi làm tròn xuống.
     * 2. Số đồng còn dư được phát mỗi người 1đ, ưu tiên người có phần lẻ lớn nhất.
     */
    private static List<ExpenseSplit> distribute(long amount, Map<Long, Double> weights) {
        double totalWeight = 0;
        for (double weight : weights.values()) totalWeight += weight;

        List<Long> ids = new ArrayList<>(weights.keySet());
        long[] floors = new long[ids.size()];
        double[] fractions = new double[ids.size()];
        List<Integer> order = new ArrayList<>();
        long allocated = 0;
        for (int i = 0; i < ids.size(); i++) {
            double exact = amount * weights.get(ids.get(i)) / totalWeight;
            floors[i] = (long) Math.floor(exact);
            fractions[i] = exact - floors[i];
            allocated += floors[i];
            order.add(i);
        }

        // Phần lẻ lớn đứng trước; bằng nhau thì giữ nguyên thứ tự thành viên.
        order.sort((a, b) -> Double.compare(fractions[b], fractions[a]));
        long remainder = amount - allocated;
        for (int k = 0; k < remainder; k++) floors[order.get(k)]++;

        List<ExpenseSplit> splits = new ArrayList<>();
        for (int i = 0; i < ids.size(); i++) splits.add(new ExpenseSplit(ids.get(i), floors[i]));
        return splits;
    }
}
