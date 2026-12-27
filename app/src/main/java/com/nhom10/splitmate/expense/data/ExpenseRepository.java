package com.nhom10.splitmate.expense.data;

import android.net.Uri;

import com.nhom10.splitmate.expense.model.Expense;
import com.nhom10.splitmate.expense.model.ExpenseSplit;

import java.util.List;
import java.util.Objects;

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

        // Khi sửa mà đổi hoặc bỏ ảnh hóa đơn thì xóa file ảnh cũ.
        Expense old = expenseDao.getById(expense.getId());
        if (old != null && !Objects.equals(old.getReceiptImagePath(), expense.getReceiptImagePath())) {
            receiptStorage.deleteReceipt(old.getReceiptImagePath());
        }
        return expenseDao.save(expense);
    }

    public void deleteExpense(long expenseId) {
        Expense old = expenseDao.getById(expenseId);
        if (old != null) receiptStorage.deleteReceipt(old.getReceiptImagePath());
        expenseDao.delete(expenseId);
    }

    /** Lưu ảnh hóa đơn vào bộ nhớ ứng dụng; trả về đường dẫn, hoặc null nếu thất bại. */
    public String saveReceipt(Uri uri) {
        return receiptStorage.saveReceipt(uri);
    }

    /** Xóa ảnh hóa đơn của mọi khoản chi trong nhóm (gọi trước khi xóa nhóm). */
    public void deleteReceiptsOfGroup(long groupId) {
        for (Expense e : expenseDao.getByGroup(groupId)) receiptStorage.deleteReceipt(e.getReceiptImagePath());
    }

    public boolean isUserInvolved(long groupId, long userId) {
        return expenseDao.isUserInvolved(groupId, userId);
    }
}
