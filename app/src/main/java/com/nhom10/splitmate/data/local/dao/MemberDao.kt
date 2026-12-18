package com.nhom10.splitmate.data.local.dao

import android.content.ContentValues
import com.nhom10.splitmate.data.local.database.SplitMateDatabase
import com.nhom10.splitmate.data.local.database.SplitMateDatabase.Companion.T_GROUP_MEMBERS
import com.nhom10.splitmate.data.local.database.SplitMateDatabase.Companion.T_USERS
import com.nhom10.splitmate.data.local.entity.UserEntity

/** Truy vấn bảng users và group_members. */
class MemberDao(private val db: SplitMateDatabase) {

    fun insertUser(user: UserEntity): Long = db.writableDatabase.insertOrThrow(
        T_USERS, null,
        ContentValues().apply {
            put("name", user.name)
            put("avatar_uri", user.avatarUri)
            put("phone_number", user.phoneNumber)
        }
    )

    fun updateUserName(userId: Long, name: String) {
        db.writableDatabase.update(
            T_USERS, ContentValues().apply { put("name", name) },
            "user_id = ?", arrayOf(userId.toString())
        )
    }

    fun getUser(userId: Long): UserEntity? = db.readableDatabase.rawQuery(
        "SELECT * FROM $T_USERS WHERE user_id = ?", arrayOf(userId.toString())
    ).mapAll(::toUser).firstOrNull()

    fun addToGroup(groupId: Long, userId: Long, joinedAt: Long): Long =
        db.writableDatabase.insertOrThrow(
            T_GROUP_MEMBERS, null,
            ContentValues().apply {
                put("group_id", groupId)
                put("user_id", userId)
                put("joined_at", joinedAt)
            }
        )

    fun removeFromGroup(groupId: Long, userId: Long) {
        db.writableDatabase.delete(
            T_GROUP_MEMBERS, "group_id = ? AND user_id = ?",
            arrayOf(groupId.toString(), userId.toString())
        )
    }

    fun getMembersOfGroup(groupId: Long): List<UserEntity> = db.readableDatabase.rawQuery(
        """
        SELECT u.* FROM $T_USERS u
        JOIN $T_GROUP_MEMBERS gm ON gm.user_id = u.user_id
        WHERE gm.group_id = ?
        ORDER BY gm.joined_at, gm.id
        """.trimIndent(),
        arrayOf(groupId.toString())
    ).mapAll(::toUser)

    fun countMembers(groupId: Long): Int = db.readableDatabase.rawQuery(
        "SELECT COUNT(*) FROM $T_GROUP_MEMBERS WHERE group_id = ?", arrayOf(groupId.toString())
    ).use { if (it.moveToFirst()) it.getInt(0) else 0 }

    fun isMember(groupId: Long, userId: Long): Boolean = db.readableDatabase.rawQuery(
        "SELECT 1 FROM $T_GROUP_MEMBERS WHERE group_id = ? AND user_id = ?",
        arrayOf(groupId.toString(), userId.toString())
    ).use { it.moveToFirst() }

    private fun toUser(c: android.database.Cursor) = UserEntity(
        userId = c.long("user_id"),
        name = c.string("name"),
        avatarUri = c.stringOrNull("avatar_uri"),
        phoneNumber = c.stringOrNull("phone_number"),
    )
}
