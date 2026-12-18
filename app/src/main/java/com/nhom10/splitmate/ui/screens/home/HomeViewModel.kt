package com.nhom10.splitmate.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nhom10.splitmate.domain.model.GroupSummary
import com.nhom10.splitmate.domain.repository.SplitMateRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn

data class HomeUiState(
    val isLoading: Boolean = true,
    val groups: List<GroupSummary> = emptyList(),
) {
    val totalBalance: Long get() = groups.sumOf { it.myBalance }
}

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class HomeViewModel(repository: SplitMateRepository) : ViewModel() {
    val uiState: StateFlow<HomeUiState> = repository.changes
        .mapLatest { HomeUiState(isLoading = false, groups = repository.getGroupSummaries()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())
}
