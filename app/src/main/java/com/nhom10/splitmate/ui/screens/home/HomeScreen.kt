package com.nhom10.splitmate.ui.screens.home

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nhom10.splitmate.R
import com.nhom10.splitmate.domain.model.GroupSummary
import com.nhom10.splitmate.ui.components.BalanceText
import com.nhom10.splitmate.ui.components.EmptyState
import com.nhom10.splitmate.ui.components.MemberAvatar
import com.nhom10.splitmate.ui.components.splitMateViewModel
import com.nhom10.splitmate.util.CurrencyFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onGroupClick: (Long) -> Unit,
    onCreateGroup: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val viewModel = splitMateViewModel { HomeViewModel(it.repository) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.title_group_list)) },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Default.Settings, stringResource(R.string.title_settings))
                    }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onCreateGroup,
                icon = { Icon(Icons.Default.Add, null) },
                text = { Text(stringResource(R.string.action_create_group)) },
            )
        },
    ) { padding ->
        when {
            state.isLoading -> LinearProgressIndicator(Modifier.fillMaxWidth().padding(padding))
            state.groups.isEmpty() -> EmptyState(
                "👥", stringResource(R.string.empty_groups), Modifier.padding(padding)
            )
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item { TotalBalanceCard(state.totalBalance) }
                items(state.groups, key = { it.group.id }) { summary ->
                    GroupCard(summary, onClick = { onGroupClick(summary.group.id) })
                }
            }
        }
    }
}

@Composable
private fun TotalBalanceCard(total: Long) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(stringResource(R.string.label_total_balance), style = MaterialTheme.typography.labelLarge)
            BalanceText(total)
            Text(
                when {
                    total > 0 -> stringResource(R.string.hint_you_receive)
                    total < 0 -> stringResource(R.string.hint_you_owe)
                    else -> stringResource(R.string.hint_all_settled)
                },
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun GroupCard(summary: GroupSummary, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            MemberAvatar(summary.group.title, summary.group.id, 48.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    summary.group.title, style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    stringResource(
                        R.string.group_card_subtitle, summary.memberCount,
                        CurrencyFormatter.format(summary.totalSpent)
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(stringResource(R.string.label_my_balance), style = MaterialTheme.typography.labelSmall)
                BalanceText(summary.myBalance)
            }
        }
    }
}
