package com.nhom10.splitmate.ui.navigation

/** Các tuyến đường (Route) của ứng dụng. */
sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Home : Screen("home")
    data object CreateGroup : Screen("create_group")
    data object Settings : Screen("settings")
    data object GroupDetail : Screen("group/{groupId}") {
        fun create(groupId: Long) = "group/$groupId"
    }
    data object AddExpense : Screen("group/{groupId}/expense/edit?expenseId={expenseId}") {
        fun create(groupId: Long, expenseId: Long? = null) =
            "group/$groupId/expense/edit" + (expenseId?.let { "?expenseId=$it" } ?: "")
    }
    data object ExpenseDetail : Screen("expense/{expenseId}") {
        fun create(expenseId: Long) = "expense/$expenseId"
    }
    data object Settlement : Screen("group/{groupId}/settlement") {
        fun create(groupId: Long) = "group/$groupId/settlement"
    }
    data object Members : Screen("group/{groupId}/members") {
        fun create(groupId: Long) = "group/$groupId/members"
    }
}
