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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Truy vấn bảng expenses và expense_splits. Ghi khoản chi và phần chia trong một transaction. */
public class ExpenseDao {
    private final SplitMateDatabase db;

    public ExpenseDao(SplitMateDatabase db) {
        this.db = db;
    }

    /** Thêm mới (id = 0) hoặc cập nhật khoản chi; trả về id. */
    public long upsert(Expense expense) {
        SQLiteDatabase w = db.getWritableDatabase();
        w.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            values.put("group_id", expense.getGroupId());
            values.put("payer_id", expense.getPayerId());
            values.put("title", expense.getTitle());
            values.put("amount", (double) expense.getAmount());
            values.put("category", expense.getCategory().name());
            values.put("split_type", expense.getSplitType().name());
            values.put("receipt_image_uri", expense.getReceiptImagePath());
            values.put("expense_date", expense.getExpenseDate());
            long id;
            if (expense.getId() == 0) {
                id = w.insertOrThrow(SplitMateDatabase.T_EXPENSES, null, values);
            } else {
                id = expense.getId();
                w.update(SplitMateDatabase.T_EXPENSES, values, "expense_id = ?", args(id));
                w.delete(SplitMateDatabase.T_SPLITS, "expense_id = ?", args(id));
            }
            for (ExpenseSplit s : expense.getSplits()) {
                ContentValues sv = new ContentValues();
                sv.put("expense_id", id);
                sv.put("user_id", s.getUserId());
                sv.put("owed_share", (double) s.getOwedShare());
                w.insertOrThrow(SplitMateDatabase.T_SPLITS, null, sv);
            }
            w.setTransactionSuccessful();
            return id;
        } finally {
            w.endTransaction();
        }
    }

    public void delete(long expenseId) {
        db.getWritableDatabase().delete(SplitMateDatabase.T_EXPENSES, "expense_id = ?", args(expenseId));
    }

    public List<Expense> getByGroup(long groupId) {
        Map<Long, List<ExpenseSplit>> splits = new HashMap<>();
        String splitSql = "SELECT s.* FROM " + SplitMateDatabase.T_SPLITS + " s JOIN "
                + SplitMateDatabase.T_EXPENSES + " e ON e.expense_id = s.expense_id WHERE e.group_id = ? "
                + "ORDER BY s.split_id";
        try (Cursor c = db.getReadableDatabase().rawQuery(splitSql, args(groupId))) {
            while (c.moveToNext()) {
                long expenseId = CursorUtils.getLong(c, "expense_id");
                List<ExpenseSplit> list = splits.get(expenseId);
                if (list == null) {
                    list = new ArrayList<>();
                    splits.put(expenseId, list);
                }
                list.add(toSplit(c));
            }
        }
        List<Expense> result = new ArrayList<>();
        String sql = "SELECT * FROM " + SplitMateDatabase.T_EXPENSES
                + " WHERE group_id = ? ORDER BY expense_date DESC, expense_id DESC";
        try (Cursor c = db.getReadableDatabase().rawQuery(sql, args(groupId))) {
            while (c.moveToNext()) {
                List<ExpenseSplit> list = splits.get(CursorUtils.getLong(c, "expense_id"));
                result.add(toExpense(c, list == null ? new ArrayList<>() : list));
            }
        }
        return result;
    }

    public Expense getById(long expenseId) {
        List<ExpenseSplit> splits = new ArrayList<>();
        try (Cursor c = db.getReadableDatabase().rawQuery("SELECT * FROM " + SplitMateDatabase.T_SPLITS
                + " WHERE expense_id = ? ORDER BY split_id", args(expenseId))) {
            while (c.moveToNext()) splits.add(toSplit(c));
        }
        try (Cursor c = db.getReadableDatabase().rawQuery("SELECT * FROM " + SplitMateDatabase.T_EXPENSES
                + " WHERE expense_id = ?", args(expenseId))) {
            return c.moveToFirst() ? toExpense(c, splits) : null;
        }
    }

    /** Thành viên có là người trả hoặc người được chia trong khoản chi nào của nhóm không. */
    public boolean isUserInvolved(long groupId, long userId) {
        String sql = "SELECT 1 FROM " + SplitMateDatabase.T_EXPENSES + " e LEFT JOIN "
                + SplitMateDatabase.T_SPLITS + " s ON s.expense_id = e.expense_id "
                + "WHERE e.group_id = ? AND (e.payer_id = ? OR s.user_id = ?) LIMIT 1";
        try (Cursor c = db.getReadableDatabase().rawQuery(sql, args(groupId, userId, userId))) {
            return c.moveToFirst();
        }
    }

    private ExpenseSplit toSplit(Cursor c) {
        return new ExpenseSplit(CursorUtils.getLong(c, "user_id"),
                Math.round(CursorUtils.getDouble(c, "owed_share")));
    }

    private Expense toExpense(Cursor c, List<ExpenseSplit> splits) {
        return new Expense(
                CursorUtils.getLong(c, "expense_id"),
                CursorUtils.getLong(c, "group_id"),
                CursorUtils.getLong(c, "payer_id"),
                CursorUtils.getString(c, "title"),
                Math.round(CursorUtils.getDouble(c, "amount")),
                Category.fromName(CursorUtils.getString(c, "category")),
                SplitType.fromName(CursorUtils.getString(c, "split_type")),
                CursorUtils.getString(c, "receipt_image_uri"),
                CursorUtils.getLong(c, "expense_date"),
                splits);
    }
}
