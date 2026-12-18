package com.nhom10.splitmate.data.local.dao

import android.content.ContentValues
import com.nhom10.splitmate.data.local.database.SplitMateDatabase
import com.nhom10.splitmate.data.local.database.SplitMateDatabase.Companion.T_EXPENSES
import com.nhom10.splitmate.data.local.database.SplitMateDatabase.Companion.T_SPLITS
import com.nhom10.splitmate.data.local.entity.ExpenseEntity
import com.nhom10.splitmate.data.local.entity.ExpenseSplitEntity

/** Truy vấn bảng expenses và expense_splits. Ghi khoản chi + phần chia trong một transaction. */
class ExpenseDao(private val db: SplitMateDatabase) {

    fun upsertWithSplits(expense: ExpenseEntity, splits: List<ExpenseSplitEntity>): Long {
        val w = db.writableDatabase
        w.beginTransaction()
        try {
            val values = ContentValues().apply {
                put("group_id", expense.groupId)
                put("payer_id", expense.payerId)
                put("title", expense.title)
                put("amount", expense.amount)
                put("category", expense.category)
                put("split_type", expense.splitType)
                put("receipt_image_uri", expense.receiptImageUri)
                put("expense_date", expense.expenseDate)
            }
            val id = if (expense.expenseId == 0L) {
                w.insertOrThrow(T_EXPENSES, null, values)
            } else {
                w.update(T_EXPENSES, values, "expense_id = ?", arrayOf(expense.expenseId.toString()))
                w.delete(T_SPLITS, "expense_id = ?", arrayOf(expense.expenseId.toString()))
                expense.expenseId
            }
            splits.forEach { s ->
                w.insertOrThrow(T_SPLITS, null, ContentValues().apply {
                    put("expense_id", id)
                    put("user_id", s.userId)
                    put("owed_share", s.owedShare)
                })
            }
            w.setTransactionSuccessful()
            return id
        } finally {
            w.endTransaction()
        }
    }

    fun delete(expenseId: Long) {
        db.writableDatabase.delete(T_EXPENSES, "expense_id = ?", arrayOf(expenseId.toString()))
    }

    fun getByGroup(groupId: Long): List<ExpenseEntity> = db.readableDatabase.rawQuery(
        "SELECT * FROM $T_EXPENSES WHERE group_id = ? ORDER BY expense_date DESC, expense_id DESC",
        arrayOf(groupId.toString())
    ).mapAll(::toExpense)

    fun getById(expenseId: Long): ExpenseEntity? = db.readableDatabase.rawQuery(
        "SELECT * FROM $T_EXPENSES WHERE expense_id = ?", arrayOf(expenseId.toString())
    ).mapAll(::toExpense).firstOrNull()

    fun getSplitsByGroup(groupId: Long): List<ExpenseSplitEntity> = db.readableDatabase.rawQuery(
        """
        SELECT s.* FROM $T_SPLITS s JOIN $T_EXPENSES e ON e.expense_id = s.expense_id
        WHERE e.group_id = ?
        """.trimIndent(),
        arrayOf(groupId.toString())
    ).mapAll(::toSplit)

    fun getSplits(expenseId: Long): List<ExpenseSplitEntity> = db.readableDatabase.rawQuery(
        "SELECT * FROM $T_SPLITS WHERE expense_id = ? ORDER BY split_id",
        arrayOf(expenseId.toString())
    ).mapAll(::toSplit)

    fun totalByGroup(groupId: Long): Double = db.readableDatabase.rawQuery(
        "SELECT COALESCE(SUM(amount), 0) FROM $T_EXPENSES WHERE group_id = ?",
        arrayOf(groupId.toString())
    ).use { if (it.moveToFirst()) it.getDouble(0) else 0.0 }

    /** Thành viên có liên quan tới khoản chi nào của nhóm (là người trả hoặc người được chia). */
    fun isUserInvolved(groupId: Long, userId: Long): Boolean = db.readableDatabase.rawQuery(
        """
        SELECT 1 FROM $T_EXPENSES e
        LEFT JOIN $T_SPLITS s ON s.expense_id = e.expense_id
        WHERE e.group_id = ? AND (e.payer_id = ? OR s.user_id = ?) LIMIT 1
        """.trimIndent(),
        arrayOf(groupId.toString(), userId.toString(), userId.toString())
    ).use { it.moveToFirst() }

    private fun toExpense(c: android.database.Cursor) = ExpenseEntity(
        expenseId = c.long("expense_id"),
        groupId = c.long("group_id"),
        payerId = c.long("payer_id"),
        title = c.string("title"),
        amount = c.double("amount"),
        category = c.string("category"),
        splitType = c.string("split_type"),
        receiptImageUri = c.stringOrNull("receipt_image_uri"),
        expenseDate = c.long("expense_date"),
    )

    private fun toSplit(c: android.database.Cursor) = ExpenseSplitEntity(
        splitId = c.long("split_id"),
        expenseId = c.long("expense_id"),
        userId = c.long("user_id"),
        owedShare = c.double("owed_share"),
    )
}
