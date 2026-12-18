package com.nhom10.splitmate.member.model;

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

    public long getId() { return id; }
    public String getName() { return name; }
    public String getPhoneNumber() { return phoneNumber; }
}
