package com.nhom10.splitmate.ui.screens.groupdetail

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nhom10.splitmate.R
import com.nhom10.splitmate.domain.model.Category
import com.nhom10.splitmate.ui.components.BalanceText
import com.nhom10.splitmate.ui.components.EmptyState
import com.nhom10.splitmate.ui.components.ExpenseItem
import com.nhom10.splitmate.ui.components.MemberAvatar
import com.nhom10.splitmate.ui.components.splitMateViewModel
import com.nhom10.splitmate.ui.screens.statistics.StatisticsTab
import com.nhom10.splitmate.util.CurrencyFormatter
import com.nhom10.splitmate.util.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupDetailScreen(
    groupId: Long,
    onBack: () -> Unit,
    onAddExpense: () -> Unit,
    onExpenseClick: (Long) -> Unit,
    onOpenSettlement: () -> Unit,
    onOpenMembers: () -> Unit,
) {
    val viewModel = splitMateViewModel(key = "group_$groupId") { GroupDetailViewModel(groupId, it.repository) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var menuOpen by remember { mutableStateOf(false) }
    var showRename by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(state.group?.title ?: "")
                        Text(
                            stringResource(R.string.label_total_spent, CurrencyFormatter.format(state.totalSpent)),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.action_back))
                    }
                },
                actions = {
                    IconButton(onClick = { menuOpen = true }) {
                        Icon(Icons.Default.MoreVert, stringResource(R.string.action_more))
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.title_settlement)) },
                            onClick = { menuOpen = false; onOpenSettlement() },
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.title_members)) },
                            onClick = { menuOpen = false; onOpenMembers() },
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.action_rename_group)) },
                            onClick = { menuOpen = false; showRename = true },
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.action_delete_group)) },
                            onClick = { menuOpen = false; showDelete = true },
                        )
                    }
                },
            )
        },
        floatingActionButton = {
            if (selectedTab == 0) {
                FloatingActionButton(onClick = onAddExpense) {
                    Icon(Icons.Default.Add, stringResource(R.string.action_add_expense))
                }
            }
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            PrimaryTabRow(selectedTabIndex = selectedTab) {
                listOf(R.string.tab_expenses, R.string.tab_balances, R.string.tab_statistics)
                    .forEachIndexed { index, res ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(stringResource(res)) },
                        )
                    }
            }
            if (state.isLoading) {
                LinearProgressIndicator(Modifier.fillMaxWidth())
            } else when (selectedTab) {
                0 -> ExpensesTab(state, viewModel, onExpenseClick)
                1 -> BalancesTab(state, onOpenSettlement)
                else -> StatisticsTab(state.allExpenses)
            }
        }
    }

    if (showRename) {
        var title by remember { mutableStateOf(state.group?.title ?: "") }
        var description by remember { mutableStateOf(state.group?.description ?: "") }
        AlertDialog(
            onDismissRequest = { showRename = false },
            title = { Text(stringResource(R.string.action_rename_group)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(title, { title = it }, label = { Text(stringResource(R.string.label_group_name)) })
                    OutlinedTextField(
                        description, { description = it },
                        label = { Text(stringResource(R.string.label_group_description)) },
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.renameGroup(title, description.ifBlank { null })
                        showRename = false
                    },
                    enabled = title.isNotBlank(),
                ) { Text(stringResource(R.string.action_save)) }
            },
            dismissButton = { TextButton({ showRename = false }) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
    if (showDelete) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text(stringResource(R.string.action_delete_group)) },
            text = { Text(stringResource(R.string.confirm_delete_group)) },
            confirmButton = {
                TextButton(onClick = { showDelete = false; viewModel.deleteGroup(onBack) }) {
                    Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton({ showDelete = false }) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
}

@Composable
private fun ExpensesTab(
    state: GroupDetailUiState,
    viewModel: GroupDetailViewModel,
    onExpenseClick: (Long) -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        if (state.allExpenses.isNotEmpty()) {
            Row(
                Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = state.filter.category == null && state.filter.monthKey == null,
                    onClick = { viewModel.setCategoryFilter(null); viewModel.setMonthFilter(null) },
                    label = { Text(stringResource(R.string.filter_all)) },
                )
                state.availableMonths.forEach { key ->
                    FilterChip(
                        selected = state.filter.monthKey == key,
                        onClick = { viewModel.setMonthFilter(if (state.filter.monthKey == key) null else key) },
                        label = { Text(stringResource(R.string.filter_month, DateUtils.monthKeyLabel(key))) },
                    )
                }
                Category.entries.filter { c -> state.allExpenses.any { it.category == c } }.forEach { c ->
                    FilterChip(
                        selected = state.filter.category == c,
                        onClick = { viewModel.setCategoryFilter(if (state.filter.category == c) null else c) },
                        label = { Text("${c.emoji} ${c.label}") },
                    )
                }
            }
        }
        if (state.filteredExpenses.isEmpty()) {
            EmptyState(
                "🧾",
                stringResource(if (state.allExpenses.isEmpty()) R.string.empty_expenses else R.string.empty_filtered),
            )
        } else {
            LazyColumn(contentPadding = PaddingValues(bottom = 88.dp)) {
                items(state.filteredExpenses, key = { it.id }) { e ->
                    ExpenseItem(e, state.memberName(e.payerId), onClick = { onExpenseClick(e.id) })
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
private fun BalancesTab(state: GroupDetailUiState, onOpenSettlement: () -> Unit) {
    LazyColumn(contentPadding = PaddingValues(vertical = 8.dp)) {
        items(state.balances, key = { it.member.id }) { b ->
            ListItem(
                leadingContent = { MemberAvatar(b.member.name, b.member.id) },
                headlineContent = {
                    Text(
                        b.member.name + if (b.member.id == state.myId) " (${stringResource(R.string.label_you)})" else "",
                        fontWeight = FontWeight.Medium,
                    )
                },
                supportingContent = {
                    Text(
                        stringResource(
                            R.string.balance_detail,
                            CurrencyFormatter.format(b.paid),
                            CurrencyFormatter.format(b.owed),
                        )
                    )
                },
                trailingContent = {
                    Column(horizontalAlignment = Alignment.End) {
                        BalanceText(b.balance)
                        Text(
                            stringResource(
                                when {
                                    b.balance > 0 -> R.string.status_receive
                                    b.balance < 0 -> R.string.status_owe
                                    else -> R.string.status_settled
                                }
                            ),
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                },
            )
        }
        item {
            Surface(Modifier.fillMaxWidth().padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(R.string.hint_settlement),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    OutlinedButton(onClick = onOpenSettlement) { Text(stringResource(R.string.title_settlement)) }
                }
            }
        }
    }
}
