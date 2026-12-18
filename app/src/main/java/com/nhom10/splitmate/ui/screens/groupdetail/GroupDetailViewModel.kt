package com.nhom10.splitmate.ui.screens.groupdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nhom10.splitmate.domain.logic.BalanceCalculator
import com.nhom10.splitmate.domain.model.Category
import com.nhom10.splitmate.domain.model.Expense
import com.nhom10.splitmate.domain.model.Group
import com.nhom10.splitmate.domain.model.Member
import com.nhom10.splitmate.domain.model.MemberBalance
import com.nhom10.splitmate.domain.repository.SplitMateRepository
import com.nhom10.splitmate.util.DateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class GroupData(
    val group: Group?,
    val members: List<Member>,
    val expenses: List<Expense>,
    val balances: List<MemberBalance>,
    val myId: Long?,
)

data class ExpenseFilter(val category: Category? = null, val monthKey: Int? = null)

data class GroupDetailUiState(
    val isLoading: Boolean = true,
    val group: Group? = null,
    val members: List<Member> = emptyList(),
    val allExpenses: List<Expense> = emptyList(),
    val filteredExpenses: List<Expense> = emptyList(),
    val balances: List<MemberBalance> = emptyList(),
    val filter: ExpenseFilter = ExpenseFilter(),
    val availableMonths: List<Int> = emptyList(),
    val myId: Long? = null,
) {
    val totalSpent: Long get() = allExpenses.sumOf { it.amount }
    fun memberName(id: Long): String = members.firstOrNull { it.id == id }?.name ?: "?"
}

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class GroupDetailViewModel(
    private val groupId: Long,
    private val repository: SplitMateRepository,
) : ViewModel() {

    private val filter = MutableStateFlow(ExpenseFilter())

    private val data = repository.changes.mapLatest {
        val members = repository.getMembers(groupId)
        val expenses = repository.getExpenses(groupId)
        val settlements = repository.getSettlements(groupId)
        GroupData(
            group = repository.getGroup(groupId),
            members = members,
            expenses = expenses,
            balances = BalanceCalculator.calculateNetBalances(members, expenses, settlements),
            myId = repository.currentUserId(),
        )
    }

    val uiState: StateFlow<GroupDetailUiState> = combine(data, filter) { d, f ->
        GroupDetailUiState(
            isLoading = false,
            group = d.group,
            members = d.members,
            allExpenses = d.expenses,
            filteredExpenses = d.expenses.filter { e ->
                (f.category == null || e.category == f.category) &&
                    (f.monthKey == null || DateUtils.monthKey(e.expenseDate) == f.monthKey)
            },
            balances = d.balances,
            filter = f,
            availableMonths = d.expenses.map { DateUtils.monthKey(it.expenseDate) }.distinct().sortedDescending(),
            myId = d.myId,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GroupDetailUiState())

    fun setCategoryFilter(category: Category?) { filter.value = filter.value.copy(category = category) }
    fun setMonthFilter(monthKey: Int?) { filter.value = filter.value.copy(monthKey = monthKey) }

    fun renameGroup(title: String, description: String?) = viewModelScope.launch {
        if (title.isNotBlank()) repository.updateGroup(groupId, title, description)
    }

    fun deleteGroup(onDone: () -> Unit) = viewModelScope.launch {
        repository.deleteGroup(groupId)
        onDone()
    }
}
