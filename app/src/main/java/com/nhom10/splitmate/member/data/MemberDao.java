package com.nhom10.splitmate.member.data;

import static com.nhom10.splitmate.core.database.CursorUtils.args;

import android.content.ContentValues;
import android.database.Cursor;

import com.nhom10.splitmate.core.database.CursorUtils;
import com.nhom10.splitmate.core.database.SplitMateDatabase;
import com.nhom10.splitmate.member.model.Member;

import java.util.ArrayList;
import java.util.List;

/** Truy vấn bảng users và group_members. */
public class MemberDao {
    private final SplitMateDatabase db;

    public MemberDao(SplitMateDatabase db) {
        this.db = db;
    }

    public long insertUser(String name) {
        ContentValues values = new ContentValues();
        values.put("name", name);
        return db.getWritableDatabase().insertOrThrow("users", null, values);
    }

    public void updateName(long userId, String name) {
        ContentValues values = new ContentValues();
        values.put("name", name);
        db.getWritableDatabase().update("users", values, "user_id = ?", args(userId));
    }

    /** Trả về null nếu không tìm thấy. */
    public Member getUser(long userId) {
        String sql = "SELECT * FROM users WHERE user_id = ?";
        try (Cursor c = db.getReadableDatabase().rawQuery(sql, args(userId))) {
            return c.moveToFirst() ? toMember(c) : null;
        }
    }

    public void addToGroup(long groupId, long userId, long joinedAt) {
        ContentValues values = new ContentValues();
        values.put("group_id", groupId);
        values.put("user_id", userId);
        values.put("joined_at", joinedAt);
        db.getWritableDatabase().insertOrThrow("group_members", null, values);
    }

    public void removeFromGroup(long groupId, long userId) {
        db.getWritableDatabase().delete("group_members", "group_id = ? AND user_id = ?", args(groupId, userId));
    }

    public List<Member> getMembersOfGroup(long groupId) {
        List<Member> members = new ArrayList<>();
        String sql = """
                SELECT users.* FROM users
                JOIN group_members ON group_members.user_id = users.user_id
                WHERE group_members.group_id = ?
                ORDER BY group_members.joined_at, group_members.id""";
        try (Cursor c = db.getReadableDatabase().rawQuery(sql, args(groupId))) {
            while (c.moveToNext()) members.add(toMember(c));
        }
        return members;
    }

    private Member toMember(Cursor c) {
        return new Member(
                CursorUtils.getLong(c, "user_id"),
                CursorUtils.getString(c, "name"),
                CursorUtils.getString(c, "phone_number"));
    }
}
