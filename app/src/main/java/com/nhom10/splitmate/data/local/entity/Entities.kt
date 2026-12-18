package com.nhom10.splitmate.data.local.entity

/** Các lớp ánh xạ bảng dữ liệu SQLite. */
data class UserEntity(
    val userId: Long = 0,
    val name: String,
    val avatarUri: String? = null,
    val phoneNumber: String? = null,
)

data class GroupEntity(
    val groupId: Long = 0,
    val title: String,
    val description: String?,
    val createdAt: Long,
)

data class GroupMemberEntity(
    val id: Long = 0,
    val groupId: Long,
    val userId: Long,
    val joinedAt: Long,
)

data class ExpenseEntity(
    val expenseId: Long = 0,
    val groupId: Long,
    val payerId: Long,
    val title: String,
    val amount: Double,
    val category: String,
    val splitType: String,
    val receiptImageUri: String?,
    val expenseDate: Long,
)

data class ExpenseSplitEntity(
    val splitId: Long = 0,
    val expenseId: Long,
    val userId: Long,
    val owedShare: Double,
)

data class SettlementEntity(
    val settlementId: Long = 0,
    val groupId: Long,
    val fromUserId: Long,
    val toUserId: Long,
    val amount: Double,
    val status: String,
    val settledAt: Long,
)
