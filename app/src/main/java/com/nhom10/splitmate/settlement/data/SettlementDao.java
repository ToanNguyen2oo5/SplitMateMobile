package com.nhom10.splitmate.settlement.data;

import static com.nhom10.splitmate.core.database.CursorUtils.args;

import android.content.ContentValues;
import android.database.Cursor;

import com.nhom10.splitmate.core.database.CursorUtils;
import com.nhom10.splitmate.core.database.SplitMateDatabase;
import com.nhom10.splitmate.settlement.model.Settlement;
import com.nhom10.splitmate.settlement.model.SettlementStatus;

import java.util.ArrayList;
import java.util.List;

/** Truy vấn bảng settlements. */
public class SettlementDao {
    private final SplitMateDatabase db;

    public SettlementDao(SplitMateDatabase db) {
        this.db = db;
    }

    public void insert(long groupId, long fromUserId, long toUserId, long amount,
                       SettlementStatus status, long settledAt) {
        ContentValues values = new ContentValues();
        values.put("group_id", groupId);
        values.put("from_user_id", fromUserId);
        values.put("to_user_id", toUserId);
        values.put("amount", amount);
        values.put("status", status.name());
        values.put("settled_at", settledAt);
        db.getWritableDatabase().insertOrThrow("settlements", null, values);
    }

    public void delete(long settlementId) {
        db.getWritableDatabase().delete("settlements", "settlement_id = ?", args(settlementId));
    }

    public List<Settlement> getByGroup(long groupId) {
        List<Settlement> settlements = new ArrayList<>();
        String sql = "SELECT * FROM settlements WHERE group_id = ? ORDER BY settled_at DESC";
        try (Cursor c = db.getReadableDatabase().rawQuery(sql, args(groupId))) {
            while (c.moveToNext()) settlements.add(toSettlement(c));
        }
        return settlements;
    }

    /** Thành viên đã từng trả nợ hoặc nhận nợ trong nhóm chưa. */
    public boolean isUserInvolved(long groupId, long userId) {
        String sql = "SELECT 1 FROM settlements WHERE group_id = ? AND (from_user_id = ? OR to_user_id = ?)";
        try (Cursor c = db.getReadableDatabase().rawQuery(sql, args(groupId, userId, userId))) {
            return c.moveToFirst();
        }
    }

    private Settlement toSettlement(Cursor c) {
        return new Settlement(
                CursorUtils.getLong(c, "settlement_id"),
                CursorUtils.getLong(c, "group_id"),
                CursorUtils.getLong(c, "from_user_id"),
                CursorUtils.getLong(c, "to_user_id"),
                CursorUtils.getLong(c, "amount"),
                SettlementStatus.valueOf(CursorUtils.getString(c, "status")),
                CursorUtils.getLong(c, "settled_at"));
    }
}
