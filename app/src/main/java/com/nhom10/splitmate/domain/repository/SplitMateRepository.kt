package com.nhom10.splitmate.domain.repository

import com.nhom10.splitmate.domain.model.Expense
import com.nhom10.splitmate.domain.model.Group
import com.nhom10.splitmate.domain.model.GroupSummary
import com.nhom10.splitmate.domain.model.Member
import com.nhom10.splitmate.domain.model.Settlement
import kotlinx.coroutines.flow.StateFlow

/** Interface trừu tượng tầng dữ liệu; tầng UI chỉ làm việc với interface này. */
interface SplitMateRepository {
    /** Tăng mỗi khi dữ liệu thay đổi, để các ViewModel tự tải lại. */
    val changes: StateFlow<Long>

    // Người dùng hiện tại
    suspend fun getOrCreateCurrentUser(defaultName: String): Member
    suspend fun currentUserId(): Long?
    suspend fun renameUser(userId: Long, name: String)

    // Nhóm
    suspend fun getGroupSummaries(): List<GroupSummary>
    suspend fun getGroup(groupId: Long): Group?
    suspend fun createGroup(title: String, description: String?, memberNames: List<String>): Long
    suspend fun updateGroup(groupId: Long, title: String, description: String?)
    suspend fun deleteGroup(groupId: Long)

    // Thành viên
    suspend fun getMembers(groupId: Long): List<Member>
    suspend fun addMember(groupId: Long, name: String): Long
    /** Trả về null nếu xóa thành công, ngược lại trả về lý do không thể xóa. */
    suspend fun removeMember(groupId: Long, userId: Long): String?

    // Khoản chi
    suspend fun getExpenses(groupId: Long): List<Expense>
    suspend fun getExpense(expenseId: Long): Expense?
    suspend fun saveExpense(expense: Expense): Long
    suspend fun deleteExpense(expenseId: Long)

    // Tất toán
    suspend fun getSettlements(groupId: Long): List<Settlement>
    suspend fun addSettlement(groupId: Long, fromUserId: Long, toUserId: Long, amount: Long): Long
    suspend fun deleteSettlement(settlementId: Long)
}
