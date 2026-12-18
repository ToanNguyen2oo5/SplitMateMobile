package com.nhom10.splitmate.data.local.dao

import android.content.ContentValues
import com.nhom10.splitmate.data.local.database.SplitMateDatabase
import com.nhom10.splitmate.data.local.database.SplitMateDatabase.Companion.T_GROUPS
import com.nhom10.splitmate.data.local.entity.GroupEntity

/** Truy vấn bảng expense_groups. */
class GroupDao(private val db: SplitMateDatabase) {

    fun insert(group: GroupEntity): Long = db.writableDatabase.insertOrThrow(
        T_GROUPS, null,
        ContentValues().apply {
            put("title", group.title)
            put("description", group.description)
            put("created_at", group.createdAt)
        }
    )

    fun update(groupId: Long, title: String, description: String?) {
        db.writableDatabase.update(
            T_GROUPS,
            ContentValues().apply {
                put("title", title)
                put("description", description)
            },
            "group_id = ?", arrayOf(groupId.toString())
        )
    }

    fun delete(groupId: Long) {
        db.writableDatabase.delete(T_GROUPS, "group_id = ?", arrayOf(groupId.toString()))
    }

    fun getAll(): List<GroupEntity> = db.readableDatabase.rawQuery(
        "SELECT * FROM $T_GROUPS ORDER BY created_at DESC", null
    ).mapAll(::toGroup)

    fun getById(groupId: Long): GroupEntity? = db.readableDatabase.rawQuery(
        "SELECT * FROM $T_GROUPS WHERE group_id = ?", arrayOf(groupId.toString())
    ).mapAll(::toGroup).firstOrNull()

    private fun toGroup(c: android.database.Cursor) = GroupEntity(
        groupId = c.long("group_id"),
        title = c.string("title"),
        description = c.stringOrNull("description"),
        createdAt = c.long("created_at"),
    )
}
