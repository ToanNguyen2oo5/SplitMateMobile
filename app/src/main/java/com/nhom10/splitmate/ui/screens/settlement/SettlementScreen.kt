package com.nhom10.splitmate.ui.screens.settlement

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nhom10.splitmate.R
import com.nhom10.splitmate.domain.model.DebtSuggestion
import com.nhom10.splitmate.ui.components.EmptyState
import com.nhom10.splitmate.ui.components.MemberAvatar
import com.nhom10.splitmate.ui.components.splitMateViewModel
import com.nhom10.splitmate.ui.theme.NegativeRed
import com.nhom10.splitmate.ui.theme.PositiveGreen
import com.nhom10.splitmate.util.CurrencyFormatter
import com.nhom10.splitmate.util.DateUtils
import com.nhom10.splitmate.util.DebtReminderNotifier
import com.nhom10.splitmate.util.ShareUtils
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettlementScreen(groupId: Long, onBack: () -> Unit) {
    val viewModel = splitMateViewModel(key = "settlement_$groupId") { SettlementViewModel(groupId, it.repository) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    var confirm by remember { mutableStateOf<DebtSuggestion?>(null) }
    val shareTitle = stringResource(R.string.action_share_result)
    val reminderSent = stringResource(R.string.msg_reminder_sent)
    val reminderDenied = stringResource(R.string.msg_reminder_denied)
    val noDebts = stringResource(R.string.msg_no_debts)

    fun sendReminder() {
        val lines = state.suggestionLines()
        val message = when {
            lines.isEmpty() -> noDebts
            DebtReminderNotifier.notifyDebts(context, groupId, state.group?.title.orEmpty(), lines) -> reminderSent
            else -> reminderDenied
        }
        scope.launch { snackbar.showSnackbar(message) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { sendReminder() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.title_settlement)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.action_back))
                    }
                },
                actions = {
                    IconButton(onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            !DebtReminderNotifier.canNotify(context)
                        ) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            sendReminder()
                        }
                    }) {
                        Icon(Icons.Default.Notifications, stringResource(R.string.action_remind))
                    }
                    IconButton(onClick = { ShareUtils.shareText(context, shareTitle, state.shareText()) }) {
                        Icon(Icons.Default.Share, shareTitle)
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        if (state.isLoading) {
            LinearProgressIndicator(Modifier.fillMaxWidth().padding(padding))
            return@Scaffold
        }
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                Text(
                    stringResource(R.string.settlement_intro, state.suggestions.size),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (state.suggestions.isEmpty()) {
                item { EmptyState("🎉", stringResource(R.string.msg_no_debts)) }
            }
            items(state.suggestions, key = { "${it.fromUserId}_${it.toUserId}" }) { s ->
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        MemberAvatar(state.memberName(s.fromUserId), s.fromUserId, 36.dp)
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                stringResource(
                                    R.string.settlement_line,
                                    state.memberName(s.fromUserId), state.memberName(s.toUserId)
                                ),
                                fontWeight = FontWeight.Medium,
                            )
                            Text(
                                CurrencyFormatter.format(s.amount),
                                color = NegativeRed,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        FilledTonalButton(onClick = { confirm = s }) {
                            Text(stringResource(R.string.action_mark_settled))
                        }
                    }
                }
            }
            if (state.history.isNotEmpty()) {
                item {
                    Spacer(Modifier.padding(top = 8.dp))
                    Text(stringResource(R.string.label_settlement_history), style = MaterialTheme.typography.titleMedium)
                }
                items(state.history, key = { it.id }) { h ->
                    ListItem(
                        headlineContent = {
                            Text(
                                stringResource(
                                    R.string.settlement_history_line,
                                    state.memberName(h.fromUserId), state.memberName(h.toUserId)
                                )
                            )
                        },
                        supportingContent = { Text(DateUtils.formatDate(h.settledAt)) },
                        trailingContent = {
                            Column(horizontalAlignment = Alignment.End) {
                                Text(CurrencyFormatter.format(h.amount), color = PositiveGreen, fontWeight = FontWeight.SemiBold)
                                TextButton(onClick = { viewModel.undoSettlement(h.id) }) {
                                    Text(stringResource(R.string.action_undo))
                                }
                            }
                        },
                    )
                }
            }
        }
    }

    confirm?.let { s ->
        AlertDialog(
            onDismissRequest = { confirm = null },
            title = { Text(stringResource(R.string.action_mark_settled)) },
            text = {
                Text(
                    stringResource(
                        R.string.confirm_settle_body,
                        state.memberName(s.fromUserId), state.memberName(s.toUserId),
                        CurrencyFormatter.format(s.amount)
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = { viewModel.markAsSettled(s); confirm = null }) {
                    Text(stringResource(R.string.action_confirm))
                }
            },
            dismissButton = { TextButton({ confirm = null }) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
}
