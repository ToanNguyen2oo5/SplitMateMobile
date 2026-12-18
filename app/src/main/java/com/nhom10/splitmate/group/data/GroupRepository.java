package com.nhom10.splitmate.group.data;

import android.database.sqlite.SQLiteDatabase;

import com.nhom10.splitmate.core.database.SplitMateDatabase;
import com.nhom10.splitmate.group.model.Group;
import com.nhom10.splitmate.member.data.MemberDao;

import java.util.List;

/** Repository của domain nhóm. Các hàm chạy đồng bộ, gọi từ luồng nền. */
public class GroupRepository {
    private final SplitMateDatabase database;
    private final GroupDao groupDao;
    private final MemberDao memberDao;

    public GroupRepository(SplitMateDatabase database, GroupDao groupDao, MemberDao memberDao) {
        this.database = database;
        this.groupDao = groupDao;
        this.memberDao = memberDao;
    }

    public List<Group> getGroups() {
        return groupDao.getAll();
    }

    public Group getGroup(long groupId) {
        return groupDao.getById(groupId);
    }

    /** Tạo nhóm, thêm người dùng hiện tại và các thành viên mới trong một transaction. */
    public long createGroup(String title, String description, long currentUserId, List<String> memberNames) {
        SQLiteDatabase w = database.getWritableDatabase();
        w.beginTransaction();
        try {
            long now = System.currentTimeMillis();
            long groupId = groupDao.insert(title.trim(), description, now);
            long order = 0;
            if (currentUserId > 0) memberDao.addToGroup(groupId, currentUserId, now + order++);
            for (String name : memberNames) {
                String trimmed = name.trim();
                if (trimmed.isEmpty()) continue;
                long userId = memberDao.insertUser(trimmed);
                memberDao.addToGroup(groupId, userId, now + order++);
            }
            w.setTransactionSuccessful();
            return groupId;
        } finally {
            w.endTransaction();
        }
    }

    public void updateGroup(long groupId, String title, String description) {
        groupDao.update(groupId, title.trim(), description);
    }

    public void deleteGroup(long groupId) {
        groupDao.delete(groupId);
    }
}
