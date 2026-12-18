package com.nhom10.splitmate.expense.logic;

import com.nhom10.splitmate.expense.model.ExpenseSplit;

import java.util.Collections;
import java.util.List;

/** Kết quả tính phần chia: thành công kèm danh sách phần chia, hoặc lỗi. */
public class SplitResult {

    public enum Error {
        INVALID_AMOUNT,
        NO_MEMBER,
        NEGATIVE_VALUE,
        PERCENT_NOT_100,
        TOTAL_MISMATCH,
    }

    private final List<ExpenseSplit> splits;
    private final Error error;

    private SplitResult(List<ExpenseSplit> splits, Error error) {
        this.splits = splits;
        this.error = error;
    }

    public static SplitResult success(List<ExpenseSplit> splits) {
        return new SplitResult(splits, null);
    }

    public static SplitResult error(Error error) {
        return new SplitResult(Collections.emptyList(), error);
    }

    public boolean isSuccess() { return error == null; }
    public List<ExpenseSplit> getSplits() { return splits; }
    public Error getError() { return error; }

    public long getTotal() {
        long total = 0;
        for (ExpenseSplit s : splits) total += s.getOwedShare();
        return total;
    }
}
