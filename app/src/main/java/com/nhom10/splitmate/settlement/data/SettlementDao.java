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

    public long insert(long groupId, long fromUserId, long toUserId, long amount,
                       SettlementStatus status, long settledAt) {
        ContentValues values = new ContentValues();
        values.put("group_id", groupId);
        values.put("from_user_id", fromUserId);
        values.put("to_user_id", toUserId);
        values.put("amount", (double) amount);
        values.put("status", status.name());
        values.put("settled_at", settledAt);
        return db.getWritableDatabase().insertOrThrow(SplitMateDatabase.T_SETTLEMENTS, null, values);
    }

    public void delete(long settlementId) {
        db.getWritableDatabase().delete(SplitMateDatabase.T_SETTLEMENTS, "settlement_id = ?", args(settlementId));
    }

    public List<Settlement> getByGroup(long groupId) {
        List<Settlement> result = new ArrayList<>();
        try (Cursor c = db.getReadableDatabase().rawQuery("SELECT * FROM " + SplitMateDatabase.T_SETTLEMENTS
                + " WHERE group_id = ? ORDER BY settled_at DESC", args(groupId))) {
            while (c.moveToNext()) {
                result.add(new Settlement(
                        CursorUtils.getLong(c, "settlement_id"),
                        CursorUtils.getLong(c, "group_id"),
                        CursorUtils.getLong(c, "from_user_id"),
                        CursorUtils.getLong(c, "to_user_id"),
                        Math.round(CursorUtils.getDouble(c, "amount")),
                        SettlementStatus.fromName(CursorUtils.getString(c, "status")),
                        CursorUtils.getLong(c, "settled_at")));
            }
        }
        return result;
    }

    public boolean isUserInvolved(long groupId, long userId) {
        try (Cursor c = db.getReadableDatabase().rawQuery("SELECT 1 FROM " + SplitMateDatabase.T_SETTLEMENTS
                + " WHERE group_id = ? AND (from_user_id = ? OR to_user_id = ?) LIMIT 1",
                args(groupId, userId, userId))) {
            return c.moveToFirst();
        }
    }
}
