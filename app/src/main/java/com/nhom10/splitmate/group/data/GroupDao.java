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
        return db.getWritableDatabase().insertOrThrow(SplitMateDatabase.T_GROUPS, null, values);
    }

    public void update(long groupId, String title, String description) {
        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("description", description);
        db.getWritableDatabase().update(SplitMateDatabase.T_GROUPS, values, "group_id = ?", args(groupId));
    }

    public void delete(long groupId) {
        db.getWritableDatabase().delete(SplitMateDatabase.T_GROUPS, "group_id = ?", args(groupId));
    }

    public List<Group> getAll() {
        List<Group> result = new ArrayList<>();
        try (Cursor c = db.getReadableDatabase().rawQuery(
                "SELECT * FROM " + SplitMateDatabase.T_GROUPS + " ORDER BY created_at DESC", null)) {
            while (c.moveToNext()) result.add(toGroup(c));
        }
        return result;
    }

    public Group getById(long groupId) {
        try (Cursor c = db.getReadableDatabase().rawQuery(
                "SELECT * FROM " + SplitMateDatabase.T_GROUPS + " WHERE group_id = ?", args(groupId))) {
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
