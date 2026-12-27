package com.nhom10.splitmate.group.data;

import static com.nhom10.splitmate.core.database.CursorUtils.args;

import android.content.ContentValues;
import android.database.Cursor;

import com.nhom10.splitmate.core.database.CursorUtils;
import com.nhom10.splitmate.core.database.SplitMateDatabase;
import com.nhom10.splitmate.group.model.Group;

import java.util.ArrayList;
import java.util.List;

/** Truy vấn bảng expense_groups. */
public class GroupDao {
    private final SplitMateDatabase db;

    public GroupDao(SplitMateDatabase db) {
        this.db = db;
    }

    public long insert(String title, String description, long createdAt) {
        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("description", description);
        values.put("created_at", createdAt);
        return db.getWritableDatabase().insertOrThrow("expense_groups", null, values);
    }

    public void update(long groupId, String title, String description) {
        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("description", description);
        db.getWritableDatabase().update("expense_groups", values, "group_id = ?", args(groupId));
    }

    public void delete(long groupId) {
        db.getWritableDatabase().delete("expense_groups", "group_id = ?", args(groupId));
    }

    public List<Group> getAll() {
        List<Group> groups = new ArrayList<>();
        String sql = "SELECT * FROM expense_groups ORDER BY created_at DESC";
        try (Cursor c = db.getReadableDatabase().rawQuery(sql, null)) {
            while (c.moveToNext()) groups.add(toGroup(c));
        }
        return groups;
    }

    /** Trả về null nếu nhóm không còn. */
    public Group getById(long groupId) {
        String sql = "SELECT * FROM expense_groups WHERE group_id = ?";
        try (Cursor c = db.getReadableDatabase().rawQuery(sql, args(groupId))) {
            return c.moveToFirst() ? toGroup(c) : null;
        }
    }

    private Group toGroup(Cursor c) {
        return new Group(
                CursorUtils.getLong(c, "group_id"),
                CursorUtils.getString(c, "title"),
                CursorUtils.getString(c, "description"),
                CursorUtils.getLong(c, "created_at"));
    }
}
