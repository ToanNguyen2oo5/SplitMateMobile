package com.nhom10.splitmate.data.repository

import android.content.Context
import androidx.core.content.edit
import com.nhom10.splitmate.data.local.dao.ExpenseDao
import com.nhom10.splitmate.data.local.dao.GroupDao
import com.nhom10.splitmate.data.local.dao.MemberDao
import com.nhom10.splitmate.data.local.dao.SettlementDao
import com.nhom10.splitmate.data.local.database.SplitMateDatabase
import com.nhom10.splitmate.data.local.entity.ExpenseEntity
import com.nhom10.splitmate.data.local.entity.ExpenseSplitEntity
import com.nhom10.splitmate.data.local.entity.GroupEntity
import com.nhom10.splitmate.data.local.entity.SettlementEntity
import com.nhom10.splitmate.data.local.entity.UserEntity
import com.nhom10.splitmate.data.storage.ImageStorageHelper
import com.nhom10.splitmate.domain.logic.BalanceCalculator
import com.nhom10.splitmate.domain.model.Category
import com.nhom10.splitmate.domain.model.Expense
import com.nhom10.splitmate.domain.model.ExpenseSplit
import com.nhom10.splitmate.domain.model.Group
import com.nhom10.splitmate.domain.model.GroupSummary
import com.nhom10.splitmate.domain.model.Member
import com.nhom10.splitmate.domain.model.Settlement
import com.nhom10.splitmate.domain.model.SettlementStatus
import com.nhom10.splitmate.domain.model.SplitType
import com.nhom10.splitmate.domain.repository.SplitMateRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import kotlin.math.roundToLong

class SplitMateRepositoryImpl(
    context: Context,
    private val database: SplitMateDatabase,
    private val imageStorage: ImageStorageHelper,
) : SplitMateRepository {

    private val groupDao = GroupDao(database)
    private val memberDao = MemberDao(database)
    private val expenseDao = ExpenseDao(database)
    private val settlementDao = SettlementDao(database)
    private val prefs = context.getSharedPreferences("splitmate_prefs", Context.MODE_PRIVATE)

    private val _changes = MutableStateFlow(0L)
    override val changes: StateFlow<Long> = _changes.asStateFlow()

    private fun notifyChanged() = _changes.update { it + 1 }

    private suspend fun <T> io(block: () -> T): T = withContext(Dispatchers.IO) { block() }

    private suspend fun <T> write(block: () -> T): T = io(block).also { notifyChanged() }

    // ---------- Người dùng hiện tại ----------

    override suspend fun getOrCreateCurrentUser(defaultName: String): Member = io {
        val savedId = prefs.getLong(KEY_CURRENT_USER, -1L)
        val existing = if (savedId > 0) memberDao.getUser(savedId) else null
        val user = existing ?: run {
            val id = memberDao.insertUser(UserEntity(name = defaultName))
            prefs.edit { putLong(KEY_CURRENT_USER, id) }
            UserEntity(userId = id, name = defaultName)
        }
        user.toMember()
    }

    override suspend fun currentUserId(): Long? = io {
        prefs.getLong(KEY_CURRENT_USER, -1L).takeIf { it > 0 }
    }

    override suspend fun renameUser(userId: Long, name: String) = write {
        memberDao.updateUserName(userId, name.trim())
    }

    // ---------- Nhóm ----------

    override suspend fun getGroupSummaries(): List<GroupSummary> = io {
        val me = prefs.getLong(KEY_CURRENT_USER, -1L)
        groupDao.getAll().map { g ->
            val members = memberDao.getMembersOfGroup(g.groupId).map { it.toMember() }
            val expenses = loadExpenses(g.groupId)
            val settlements = settlementDao.getByGroup(g.groupId).map { it.toSettlement() }
            val myBalance = BalanceCalculator.calculateNetBalances(members, expenses, settlements)
                .firstOrNull { it.member.id == me }?.balance ?: 0L
            GroupSummary(
                group = g.toGroup(),
                memberCount = members.size,
                totalSpent = expenses.sumOf { it.amount },
                myBalance = myBalance,
            )
        }
    }

    override suspend fun getGroup(groupId: Long): Group? = io { groupDao.getById(groupId)?.toGroup() }

    override suspend fun createGroup(
        title: String,
        description: String?,
        memberNames: List<String>,
    ): Long = write {
        val w = database.writableDatabase
        w.beginTransaction()
        try {
            val now = System.currentTimeMillis()
            val groupId = groupDao.insert(
                GroupEntity(title = title.trim(), description = description?.trim(), createdAt = now)
            )
            val me = prefs.getLong(KEY_CURRENT_USER, -1L)
            var order = 0L
            if (me > 0) memberDao.addToGroup(groupId, me, now + order++)
            memberNames.map { it.trim() }.filter { it.isNotEmpty() }.forEach { name ->
                val userId = memberDao.insertUser(UserEntity(name = name))
                memberDao.addToGroup(groupId, userId, now + order++)
            }
            w.setTransactionSuccessful()
            groupId
        } finally {
            w.endTransaction()
        }
    }

    override suspend fun updateGroup(groupId: Long, title: String, description: String?) = write {
        groupDao.update(groupId, title.trim(), description?.trim())
    }

    override suspend fun deleteGroup(groupId: Long) = write {
        expenseDao.getByGroup(groupId).forEach { imageStorage.deleteReceipt(it.receiptImageUri) }
        groupDao.delete(groupId)
    }

    // ---------- Thành viên ----------

    override suspend fun getMembers(groupId: Long): List<Member> = io {
        memberDao.getMembersOfGroup(groupId).map { it.toMember() }
    }

    override suspend fun addMember(groupId: Long, name: String): Long = write {
        val userId = memberDao.insertUser(UserEntity(name = name.trim()))
        memberDao.addToGroup(groupId, userId, System.currentTimeMillis())
        userId
    }

    override suspend fun removeMember(groupId: Long, userId: Long): String? {
        val reason = io {
            val members = memberDao.getMembersOfGroup(groupId).map { it.toMember() }
            val balance = BalanceCalculator.calculateNetBalances(
                members, loadExpenses(groupId),
                settlementDao.getByGroup(groupId).map { it.toSettlement() }
            ).firstOrNull { it.member.id == userId }?.balance ?: 0L
            when {
                userId == prefs.getLong(KEY_CURRENT_USER, -1L) ->
                    "Không thể xóa chính bạn khỏi nhóm."
                balance != 0L ->
                    "Thành viên còn số dư khác 0, cần tất toán trước khi xóa."
                expenseDao.isUserInvolved(groupId, userId) || settlementDao.isUserInvolved(groupId, userId) ->
                    "Thành viên đã có trong các khoản chi hoặc giao dịch tất toán của nhóm."
                else -> {
                    memberDao.removeFromGroup(groupId, userId)
                    null
                }
            }
        }
        if (reason == null) notifyChanged()
        return reason
    }

    // ---------- Khoản chi ----------

    override suspend fun getExpenses(groupId: Long): List<Expense> = io { loadExpenses(groupId) }

    private fun loadExpenses(groupId: Long): List<Expense> {
        val splitsByExpense = expenseDao.getSplitsByGroup(groupId).groupBy { it.expenseId }
        return expenseDao.getByGroup(groupId).map { it.toExpense(splitsByExpense[it.expenseId].orEmpty()) }
    }

    override suspend fun getExpense(expenseId: Long): Expense? = io {
        expenseDao.getById(expenseId)?.toExpense(expenseDao.getSplits(expenseId))
    }

    override suspend fun saveExpense(expense: Expense): Long = write {
        require(expense.amount > 0) { "Số tiền phải lớn hơn 0" }
        require(expense.splits.sumOf { it.owedShare } == expense.amount) {
            "Tổng phần chia không khớp với số tiền khoản chi"
        }
        if (expense.id != 0L) {
            val old = expenseDao.getById(expense.id)?.receiptImageUri
            if (old != null && old != expense.receiptImageUri) imageStorage.deleteReceipt(old)
        }
        expenseDao.upsertWithSplits(
            ExpenseEntity(
                expenseId = expense.id,
                groupId = expense.groupId,
                payerId = expense.payerId,
                title = expense.title.trim(),
                amount = expense.amount.toDouble(),
                category = expense.category.name,
                splitType = expense.splitType.name,
                receiptImageUri = expense.receiptImageUri,
                expenseDate = expense.expenseDate,
            ),
            expense.splits.map {
                ExpenseSplitEntity(expenseId = expense.id, userId = it.userId, owedShare = it.owedShare.toDouble())
            }
        )
    }

    override suspend fun deleteExpense(expenseId: Long) = write {
        imageStorage.deleteReceipt(expenseDao.getById(expenseId)?.receiptImageUri)
        expenseDao.delete(expenseId)
    }

    // ---------- Tất toán ----------

    override suspend fun getSettlements(groupId: Long): List<Settlement> = io {
        settlementDao.getByGroup(groupId).map { it.toSettlement() }
    }

    override suspend fun addSettlement(groupId: Long, fromUserId: Long, toUserId: Long, amount: Long): Long =
        write {
            settlementDao.insert(
                SettlementEntity(
                    groupId = groupId,
                    fromUserId = fromUserId,
                    toUserId = toUserId,
                    amount = amount.toDouble(),
                    status = SettlementStatus.COMPLETED.name,
                    settledAt = System.currentTimeMillis(),
                )
            )
        }

    override suspend fun deleteSettlement(settlementId: Long) = write { settlementDao.delete(settlementId) }

    // ---------- Ánh xạ ----------

    private fun UserEntity.toMember() = Member(userId, name, phoneNumber)
    private fun GroupEntity.toGroup() = Group(groupId, title, description, createdAt)
    private fun ExpenseEntity.toExpense(splits: List<ExpenseSplitEntity>) = Expense(
        id = expenseId,
        groupId = groupId,
        payerId = payerId,
        title = title,
        amount = amount.roundToLong(),
        category = Category.fromName(category),
        splitType = runCatching { SplitType.valueOf(splitType) }.getOrDefault(SplitType.EQUAL),
        receiptImageUri = receiptImageUri,
        expenseDate = expenseDate,
        splits = splits.map { ExpenseSplit(it.userId, it.owedShare.roundToLong()) },
    )

    private fun SettlementEntity.toSettlement() = Settlement(
        id = settlementId,
        groupId = groupId,
        fromUserId = fromUserId,
        toUserId = toUserId,
        amount = amount.roundToLong(),
        status = runCatching { SettlementStatus.valueOf(status) }.getOrDefault(SettlementStatus.COMPLETED),
        settledAt = settledAt,
    )

    companion object {
        private const val KEY_CURRENT_USER = "current_user_id"
    }
}
