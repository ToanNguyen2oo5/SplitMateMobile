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
        return db.getWritableDatabase().insertOrThrow(SplitMateDatabase.T_USERS, null, values);
    }

    public void updateName(long userId, String name) {
        ContentValues values = new ContentValues();
        values.put("name", name);
        db.getWritableDatabase().update(SplitMateDatabase.T_USERS, values, "user_id = ?", args(userId));
    }

    public Member getUser(long userId) {
        try (Cursor c = db.getReadableDatabase().rawQuery(
                "SELECT * FROM " + SplitMateDatabase.T_USERS + " WHERE user_id = ?", args(userId))) {
            return c.moveToFirst() ? toMember(c) : null;
        }
    }

    public void addToGroup(long groupId, long userId, long joinedAt) {
        ContentValues values = new ContentValues();
        values.put("group_id", groupId);
        values.put("user_id", userId);
        values.put("joined_at", joinedAt);
        db.getWritableDatabase().insertOrThrow(SplitMateDatabase.T_GROUP_MEMBERS, null, values);
    }

    public void removeFromGroup(long groupId, long userId) {
        db.getWritableDatabase().delete(SplitMateDatabase.T_GROUP_MEMBERS,
                "group_id = ? AND user_id = ?", args(groupId, userId));
    }

    public List<Member> getMembersOfGroup(long groupId) {
        List<Member> result = new ArrayList<>();
        String sql = "SELECT u.* FROM " + SplitMateDatabase.T_USERS + " u "
                + "JOIN " + SplitMateDatabase.T_GROUP_MEMBERS + " gm ON gm.user_id = u.user_id "
                + "WHERE gm.group_id = ? ORDER BY gm.joined_at, gm.id";
        try (Cursor c = db.getReadableDatabase().rawQuery(sql, args(groupId))) {
            while (c.moveToNext()) result.add(toMember(c));
        }
        return result;
    }

    private Member toMember(Cursor c) {
        return new Member(
                CursorUtils.getLong(c, "user_id"),
                CursorUtils.getString(c, "name"),
                CursorUtils.getString(c, "phone_number"));
    }
}
