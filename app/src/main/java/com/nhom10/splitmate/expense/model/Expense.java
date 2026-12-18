package com.nhom10.splitmate.expense.model;

import java.util.ArrayList;
import java.util.List;

/** Khoản chi (bảng expenses) kèm danh sách phần chia (bảng expense_splits). */
public class Expense {
    private final long id;
    private final long groupId;
    private final long payerId;
    private final String title;
    private final long amount;
    private final Category category;
    private final SplitType splitType;
    private final String receiptImagePath;
    private final long expenseDate;
    private final List<ExpenseSplit> splits;

    public Expense(long id, long groupId, long payerId, String title, long amount, Category category,
                   SplitType splitType, String receiptImagePath, long expenseDate, List<ExpenseSplit> splits) {
        this.id = id;
        this.groupId = groupId;
        this.payerId = payerId;
        this.title = title;
        this.amount = amount;
        this.category = category;
        this.splitType = splitType;
        this.receiptImagePath = receiptImagePath;
        this.expenseDate = expenseDate;
        this.splits = new ArrayList<>(splits);
    }

    public long getId() { return id; }
    public long getGroupId() { return groupId; }
    public long getPayerId() { return payerId; }
    public String getTitle() { return title; }
    public long getAmount() { return amount; }
    public Category getCategory() { return category; }
    public SplitType getSplitType() { return splitType; }
    public String getReceiptImagePath() { return receiptImagePath; }
    public long getExpenseDate() { return expenseDate; }
    public List<ExpenseSplit> getSplits() { return splits; }

    public Long getShareOf(long userId) {
        for (ExpenseSplit s : splits) if (s.getUserId() == userId) return s.getOwedShare();
        return null;
    }
}
