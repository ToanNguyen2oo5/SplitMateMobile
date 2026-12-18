package com.nhom10.splitmate.expense.data;

import com.nhom10.splitmate.expense.model.Expense;
import com.nhom10.splitmate.expense.model.ExpenseSplit;

import java.util.List;

/** Repository của domain khoản chi. Các hàm chạy đồng bộ, gọi từ luồng nền. */
public class ExpenseRepository {
    private final ExpenseDao expenseDao;
    private final ReceiptStorage receiptStorage;

    public ExpenseRepository(ExpenseDao expenseDao, ReceiptStorage receiptStorage) {
        this.expenseDao = expenseDao;
        this.receiptStorage = receiptStorage;
    }

    public List<Expense> getExpenses(long groupId) {
        return expenseDao.getByGroup(groupId);
    }

    public Expense getExpense(long expenseId) {
        return expenseDao.getById(expenseId);
    }

    /** Lưu khoản chi; kiểm tra tổng phần chia khớp số tiền trước khi ghi (NFR-07, NFR-08). */
    public long saveExpense(Expense expense) {
        if (expense.getAmount() <= 0) throw new IllegalArgumentException("Số tiền phải lớn hơn 0");
        long total = 0;
        for (ExpenseSplit s : expense.getSplits()) total += s.getOwedShare();
        if (total != expense.getAmount()) {
            throw new IllegalArgumentException("Tổng phần chia không khớp với số tiền khoản chi");
        }
        if (expense.getId() != 0) {
            Expense old = expenseDao.getById(expense.getId());
            if (old != null && old.getReceiptImagePath() != null
                    && !old.getReceiptImagePath().equals(expense.getReceiptImagePath())) {
                receiptStorage.deleteReceipt(old.getReceiptImagePath());
            }
        }
        return expenseDao.upsert(expense);
    }

    public void deleteExpense(long expenseId) {
        Expense old = expenseDao.getById(expenseId);
        if (old != null) receiptStorage.deleteReceipt(old.getReceiptImagePath());
        expenseDao.delete(expenseId);
    }

    /** Xóa ảnh hóa đơn của mọi khoản chi trong nhóm (gọi trước khi xóa nhóm). */
    public void deleteReceiptsOfGroup(long groupId) {
        for (Expense e : expenseDao.getByGroup(groupId)) receiptStorage.deleteReceipt(e.getReceiptImagePath());
    }

    public boolean isUserInvolved(long groupId, long userId) {
        return expenseDao.isUserInvolved(groupId, userId);
    }

    public ReceiptStorage getReceiptStorage() {
        return receiptStorage;
    }
}
