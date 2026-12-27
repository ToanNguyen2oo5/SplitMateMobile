package com.nhom10.splitmate.member.model;

import java.util.List;

/** Thành viên (bảng users). Thành viên chỉ cần tên, không cần tài khoản. */
public class Member {
    private final long id;
    private final String name;
    private final String phoneNumber;

    public Member(long id, String name, String phoneNumber) {
        this.id = id;
        this.name = name;
        this.phoneNumber = phoneNumber;
    }

    /** Tìm tên theo id trong danh sách thành viên. */
    public static String findName(List<Member> members, long id) {
        for (Member member : members) if (member.id == id) return member.name;
        return "?";
    }

    public long getId() { return id; }
    public String getName() { return name; }
    public String getPhoneNumber() { return phoneNumber; }
}
