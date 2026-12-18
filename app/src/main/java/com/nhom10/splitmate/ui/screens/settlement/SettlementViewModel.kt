package com.nhom10.splitmate.ui.screens.settlement

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nhom10.splitmate.domain.logic.BalanceCalculator
import com.nhom10.splitmate.domain.logic.DebtSimplifier
import com.nhom10.splitmate.domain.model.DebtSuggestion
import com.nhom10.splitmate.domain.model.Group
import com.nhom10.splitmate.domain.model.Member
import com.nhom10.splitmate.domain.model.Settlement
import com.nhom10.splitmate.domain.repository.SplitMateRepository
import com.nhom10.splitmate.util.CurrencyFormatter
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettlementUiState(
    val isLoading: Boolean = true,
    val group: Group? = null,
    val members: List<Member> = emptyList(),
    val suggestions: List<DebtSuggestion> = emptyList(),
    val history: List<Settlement> = emptyList(),
) {
    fun memberName(id: Long) = members.firstOrNull { it.id == id }?.name ?: "?"

    fun suggestionLines(): List<String> = suggestions.map {
        "${memberName(it.fromUserId)} → ${memberName(it.toUserId)}: ${CurrencyFormatter.format(it.amount)}"
    }

    /** Nội dung văn bản để chia sẻ qua Android Sharesheet. */
    fun shareText(): String = buildString {
        appendLine("💸 SplitMate – Tổng kết công nợ nhóm \"${group?.title.orEmpty()}\"")
        if (suggestions.isEmpty()) {
            appendLine("Mọi người đã thanh toán xong, không còn khoản nợ nào.")
        } else {
            suggestionLines().forEachIndexed { i, line -> appendLine("${i + 1}. $line") }
        }
    }.trim()
}

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class SettlementViewModel(
    private val groupId: Long,
    private val repository: SplitMateRepository,
) : ViewModel() {

    val uiState: StateFlow<SettlementUiState> = repository.changes.mapLatest {
        val members = repository.getMembers(groupId)
        val expenses = repository.getExpenses(groupId)
        val settlements = repository.getSettlements(groupId)
        val balances = BalanceCalculator.calculateNetBalances(members, expenses, settlements)
        SettlementUiState(
            isLoading = false,
            group = repository.getGroup(groupId),
            members = members,
            suggestions = DebtSimplifier.simplifyDebts(balances.associate { it.member.id to it.balance }),
            history = settlements,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettlementUiState())

    fun markAsSettled(suggestion: DebtSuggestion) {
        viewModelScope.launch {
            repository.addSettlement(groupId, suggestion.fromUserId, suggestion.toUserId, suggestion.amount)
        }
    }

    fun undoSettlement(settlementId: Long) {
        viewModelScope.launch { repository.deleteSettlement(settlementId) }
    }
}
