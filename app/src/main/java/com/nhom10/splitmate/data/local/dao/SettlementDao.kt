package com.nhom10.splitmate.data.local.dao

import android.content.ContentValues
import com.nhom10.splitmate.data.local.database.SplitMateDatabase
import com.nhom10.splitmate.data.local.database.SplitMateDatabase.Companion.T_SETTLEMENTS
import com.nhom10.splitmate.data.local.entity.SettlementEntity

/** Truy vấn bảng settlements. */
class SettlementDao(private val db: SplitMateDatabase) {

    fun insert(s: SettlementEntity): Long = db.writableDatabase.insertOrThrow(
        T_SETTLEMENTS, null,
        ContentValues().apply {
            put("group_id", s.groupId)
            put("from_user_id", s.fromUserId)
            put("to_user_id", s.toUserId)
            put("amount", s.amount)
            put("status", s.status)
            put("settled_at", s.settledAt)
        }
    )

    fun delete(settlementId: Long) {
        db.writableDatabase.delete(
            T_SETTLEMENTS, "settlement_id = ?", arrayOf(settlementId.toString())
        )
    }

    fun getByGroup(groupId: Long): List<SettlementEntity> = db.readableDatabase.rawQuery(
        "SELECT * FROM $T_SETTLEMENTS WHERE group_id = ? ORDER BY settled_at DESC",
        arrayOf(groupId.toString())
    ).mapAll { c ->
        SettlementEntity(
            settlementId = c.long("settlement_id"),
            groupId = c.long("group_id"),
            fromUserId = c.long("from_user_id"),
            toUserId = c.long("to_user_id"),
            amount = c.double("amount"),
            status = c.string("status"),
            settledAt = c.long("settled_at"),
        )
    }

    fun isUserInvolved(groupId: Long, userId: Long): Boolean = db.readableDatabase.rawQuery(
        "SELECT 1 FROM $T_SETTLEMENTS WHERE group_id = ? AND (from_user_id = ? OR to_user_id = ?) LIMIT 1",
        arrayOf(groupId.toString(), userId.toString(), userId.toString())
    ).use { it.moveToFirst() }
}
