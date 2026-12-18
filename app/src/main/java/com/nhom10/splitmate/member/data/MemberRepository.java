package com.nhom10.splitmate.member.data;

import com.nhom10.splitmate.core.session.CurrentUserManager;
import com.nhom10.splitmate.member.model.Member;

import java.util.List;

/** Repository của domain thành viên. Các hàm chạy đồng bộ, gọi từ luồng nền. */
public class MemberRepository {
    private final MemberDao memberDao;
    private final CurrentUserManager currentUser;

    public MemberRepository(MemberDao memberDao, CurrentUserManager currentUser) {
        this.memberDao = memberDao;
        this.currentUser = currentUser;
    }

    /** Lấy người dùng hiện tại; tạo mới với [defaultName] nếu chưa có. */
    public Member getOrCreateCurrentUser(String defaultName) {
        long id = currentUser.getCurrentUserId();
        Member existing = id > 0 ? memberDao.getUser(id) : null;
        if (existing != null) return existing;
        long newId = memberDao.insertUser(defaultName);
        currentUser.setCurrentUserId(newId);
        return new Member(newId, defaultName, null);
    }

    public long getCurrentUserId() {
        return currentUser.getCurrentUserId();
    }

    public List<Member> getMembers(long groupId) {
        return memberDao.getMembersOfGroup(groupId);
    }

    public long addMember(long groupId, String name) {
        long userId = memberDao.insertUser(name.trim());
        memberDao.addToGroup(groupId, userId, System.currentTimeMillis());
        return userId;
    }

    public void rename(long userId, String name) {
        memberDao.updateName(userId, name.trim());
    }

    public void removeFromGroup(long groupId, long userId) {
        memberDao.removeFromGroup(groupId, userId);
    }

    public MemberDao getDao() {
        return memberDao;
    }
}
