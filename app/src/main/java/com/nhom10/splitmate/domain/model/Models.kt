package com.nhom10.splitmate.domain.model

/** Kiểu chia khoản chi. */
enum class SplitType { EQUAL, PERCENTAGE, CUSTOM_AMOUNT }

/** Trạng thái giao dịch tất toán. */
enum class SettlementStatus { PENDING, COMPLETED }

/** Danh mục chi tiêu mặc định. */
enum class Category(val label: String, val emoji: String) {
    FOOD("Ăn uống", "🍜"),
    ACCOMMODATION("Lưu trú", "🏠"),
    TRANSPORT("Di chuyển", "🚗"),
    UTILITIES("Điện nước", "💡"),
    SHOPPING("Mua sắm", "🛒"),
    ENTERTAINMENT("Giải trí", "🎉"),
    OTHER("Khác", "📦");

    companion object {
        fun fromName(name: String?): Category = entries.firstOrNull { it.name == name } ?: OTHER
    }
}

data class Member(
    val id: Long,
    val name: String,
    val phoneNumber: String? = null,
)

data class Group(
    val id: Long,
    val title: String,
    val description: String?,
    val createdAt: Long,
)

data class ExpenseSplit(
    val userId: Long,
    /** Số tiền (VNĐ) thành viên phải chịu. */
    val owedShare: Long,
)

data class Expense(
    val id: Long,
    val groupId: Long,
    val payerId: Long,
    val title: String,
    val amount: Long,
    val category: Category,
    val splitType: SplitType,
    val receiptImageUri: String?,
    val expenseDate: Long,
    val splits: List<ExpenseSplit>,
)

data class Settlement(
    val id: Long,
    val groupId: Long,
    val fromUserId: Long,
    val toUserId: Long,
    val amount: Long,
    val status: SettlementStatus,
    val settledAt: Long,
)

/** Đề xuất một giao dịch chuyển tiền sau khi tối giản công nợ. */
data class DebtSuggestion(
    val fromUserId: Long,
    val toUserId: Long,
    val amount: Long,
)

/** Số dư của một thành viên: dương = được nhận, âm = phải trả. */
data class MemberBalance(
    val member: Member,
    val paid: Long,
    val owed: Long,
    val balance: Long,
)

/** Thông tin tổng quan để hiển thị trên màn hình danh sách nhóm. */
data class GroupSummary(
    val group: Group,
    val memberCount: Int,
    val totalSpent: Long,
    val myBalance: Long,
)
