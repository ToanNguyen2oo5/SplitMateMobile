package com.nhom10.splitmate.group.model;

/** Nhóm chi tiêu (bảng expense_groups). */
public class Group {
    private final long id;
    private final String title;
    private final String description;
    private final long createdAt;

    public Group(long id, String title, String description, long createdAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.createdAt = createdAt;
    }

    public long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public long getCreatedAt() { return createdAt; }
}
