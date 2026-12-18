package com.nhom10.splitmate.ui.screens.members

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.nhom10.splitmate.R
import com.nhom10.splitmate.domain.logic.BalanceCalculator
import com.nhom10.splitmate.domain.model.Member
import com.nhom10.splitmate.domain.model.MemberBalance
import com.nhom10.splitmate.domain.repository.SplitMateRepository
import com.nhom10.splitmate.ui.components.BalanceText
import com.nhom10.splitmate.ui.components.MemberAvatar
import com.nhom10.splitmate.ui.components.splitMateViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MembersUiState(
    val balances: List<MemberBalance> = emptyList(),
    val myId: Long? = null,
)

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class MembersViewModel(
    private val groupId: Long,
    private val repository: SplitMateRepository,
) : ViewModel() {
    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages

    val uiState: StateFlow<MembersUiState> = repository.changes.mapLatest {
        val members = repository.getMembers(groupId)
        MembersUiState(
            balances = BalanceCalculator.calculateNetBalances(
                members, repository.getExpenses(groupId), repository.getSettlements(groupId)
            ),
            myId = repository.currentUserId(),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MembersUiState())

    fun addMember(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch { repository.addMember(groupId, name) }
    }

    fun rename(member: Member, name: String) {
        if (name.isBlank()) return
        viewModelScope.launch { repository.renameUser(member.id, name) }
    }

    fun remove(member: Member) {
        viewModelScope.launch {
            val reason = repository.removeMember(groupId, member.id)
            _messages.emit(reason ?: "Đã xóa ${member.name} khỏi nhóm")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MembersScreen(groupId: Long, onBack: () -> Unit) {
    val viewModel = splitMateViewModel(key = "members_$groupId") { MembersViewModel(groupId, it.repository) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var showAdd by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Member?>(null) }
    var deleting by remember { mutableStateOf<Member?>(null) }

    LaunchedEffect(viewModel) { viewModel.messages.collect { snackbar.showSnackbar(it) } }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.title_members)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.action_back))
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAdd = true }) {
                Icon(Icons.Default.Add, stringResource(R.string.action_add_member))
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding)) {
            items(state.balances, key = { it.member.id }) { b ->
                ListItem(
                    leadingContent = { MemberAvatar(b.member.name, b.member.id) },
                    headlineContent = {
                        Text(b.member.name + if (b.member.id == state.myId) " (${stringResource(R.string.label_you)})" else "")
                    },
                    supportingContent = { BalanceText(b.balance, bold = false) },
                    trailingContent = {
                        androidx.compose.foundation.layout.Row {
                            IconButton(onClick = { editing = b.member }) {
                                Icon(Icons.Default.Edit, stringResource(R.string.action_edit))
                            }
                            IconButton(onClick = { deleting = b.member }) {
                                Icon(Icons.Default.Delete, stringResource(R.string.action_delete))
                            }
                        }
                    },
                )
                HorizontalDivider()
            }
        }
    }

    if (showAdd) {
        NameDialog(
            title = stringResource(R.string.action_add_member),
            initial = "",
            onDismiss = { showAdd = false },
            onConfirm = { viewModel.addMember(it); showAdd = false },
        )
    }
    editing?.let { m ->
        NameDialog(
            title = stringResource(R.string.action_rename_member),
            initial = m.name,
            onDismiss = { editing = null },
            onConfirm = { viewModel.rename(m, it); editing = null },
        )
    }
    deleting?.let { m ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text(stringResource(R.string.action_remove_member)) },
            text = { Text(stringResource(R.string.confirm_remove_member, m.name)) },
            confirmButton = {
                TextButton(onClick = { viewModel.remove(m); deleting = null }) {
                    Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton({ deleting = null }) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
}

@Composable
private fun NameDialog(title: String, initial: String, onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var name by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.label_member_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(name.trim()) }, enabled = name.isNotBlank()) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = { TextButton(onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}
