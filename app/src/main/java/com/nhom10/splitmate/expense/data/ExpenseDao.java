package com.nhom10.splitmate.expense.data;

import static com.nhom10.splitmate.core.database.CursorUtils.args;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.nhom10.splitmate.core.database.CursorUtils;
import com.nhom10.splitmate.core.database.SplitMateDatabase;
import com.nhom10.splitmate.expense.model.Category;
import com.nhom10.splitmate.expense.model.Expense;
import com.nhom10.splitmate.expense.model.ExpenseSplit;
import com.nhom10.splitmate.expense.model.SplitType;

import java.util.ArrayList;
import java.util.List;

/** Truy vấn bảng expenses và expense_splits. */
public class ExpenseDao {
    private final SplitMateDatabase db;

    public ExpenseDao(SplitMateDatabase db) {
        this.db = db;
    }

    /** Thêm mới (id = 0) hoặc cập nhật khoản chi cùng các phần chia trong một transaction; trả về id. */
    public long save(Expense expense) {
        SQLiteDatabase w = db.getWritableDatabase();
        w.beginTransaction();
        try {
            long id = expense.getId();
            if (id == 0) {
                id = w.insertOrThrow("expenses", null, toValues(expense));
            } else {
                w.update("expenses", toValues(expense), "expense_id = ?", args(id));
                w.delete("expense_splits", "expense_id = ?", args(id));
            }
            for (ExpenseSplit split : expense.getSplits()) {
                ContentValues values = new ContentValues();
                values.put("expense_id", id);
                values.put("user_id", split.getUserId());
                values.put("owed_share", split.getOwedShare());
                w.insertOrThrow("expense_splits", null, values);
            }
            w.setTransactionSuccessful();
            return id;
        } finally {
            w.endTransaction();
        }
    }

    public void delete(long expenseId) {
        db.getWritableDatabase().delete("expenses", "expense_id = ?", args(expenseId));
    }

    /** Khoản chi của nhóm, mới nhất trước. */
    public List<Expense> getByGroup(long groupId) {
        List<Expense> expenses = new ArrayList<>();
        String sql = "SELECT * FROM expenses WHERE group_id = ? ORDER BY expense_date DESC, expense_id DESC";
        try (Cursor c = db.getReadableDatabase().rawQuery(sql, args(groupId))) {
            while (c.moveToNext()) expenses.add(toExpense(c));
        }
        return expenses;
    }

    /** Trả về null nếu khoản chi không còn. */
    public Expense getById(long expenseId) {
        String sql = "SELECT * FROM expenses WHERE expense_id = ?";
        try (Cursor c = db.getReadableDatabase().rawQuery(sql, args(expenseId))) {
            return c.moveToFirst() ? toExpense(c) : null;
        }
    }

    /** Thành viên có là người trả hoặc người được chia trong khoản chi nào của nhóm không. */
    public boolean isUserInvolved(long groupId, long userId) {
        String sql = """
                SELECT 1 FROM expenses
                LEFT JOIN expense_splits ON expense_splits.expense_id = expenses.expense_id
                WHERE expenses.group_id = ? AND (expenses.payer_id = ? OR expense_splits.user_id = ?)""";
        try (Cursor c = db.getReadableDatabase().rawQuery(sql, args(groupId, userId, userId))) {
            return c.moveToFirst();
        }
    }

    private List<ExpenseSplit> getSplits(long expenseId) {
        List<ExpenseSplit> splits = new ArrayList<>();
        String sql = "SELECT * FROM expense_splits WHERE expense_id = ? ORDER BY split_id";
        try (Cursor c = db.getReadableDatabase().rawQuery(sql, args(expenseId))) {
            while (c.moveToNext()) {
                splits.add(new ExpenseSplit(CursorUtils.getLong(c, "user_id"), CursorUtils.getLong(c, "owed_share")));
            }
        }
        return splits;
    }

    private ContentValues toValues(Expense expense) {
        ContentValues values = new ContentValues();
        values.put("group_id", expense.getGroupId());
        values.put("payer_id", expense.getPayerId());
        values.put("title", expense.getTitle());
        values.put("amount", expense.getAmount());
        values.put("category", expense.getCategory().name());
        values.put("split_type", expense.getSplitType().name());
        values.put("receipt_image_uri", expense.getReceiptImagePath());
        values.put("expense_date", expense.getExpenseDate());
        return values;
    }

    private Expense toExpense(Cursor c) {
        long id = CursorUtils.getLong(c, "expense_id");
        return new Expense(
                id,
                CursorUtils.getLong(c, "group_id"),
                CursorUtils.getLong(c, "payer_id"),
                CursorUtils.getString(c, "title"),
                CursorUtils.getLong(c, "amount"),
                Category.valueOf(CursorUtils.getString(c, "category")),
                SplitType.valueOf(CursorUtils.getString(c, "split_type")),
                CursorUtils.getString(c, "receipt_image_uri"),
                CursorUtils.getLong(c, "expense_date"),
                getSplits(id));
    }
}
