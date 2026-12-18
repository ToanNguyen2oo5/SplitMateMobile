package com.nhom10.splitmate.ui.screens.expensedetail

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.nhom10.splitmate.R
import com.nhom10.splitmate.domain.model.Expense
import com.nhom10.splitmate.domain.model.Member
import com.nhom10.splitmate.domain.model.SplitType
import com.nhom10.splitmate.domain.repository.SplitMateRepository
import com.nhom10.splitmate.ui.components.MemberAvatar
import com.nhom10.splitmate.ui.components.splitMateViewModel
import com.nhom10.splitmate.util.CurrencyFormatter
import com.nhom10.splitmate.util.DateUtils
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ExpenseDetailUiState(
    val isLoading: Boolean = true,
    val expense: Expense? = null,
    val members: List<Member> = emptyList(),
) {
    fun memberName(id: Long) = members.firstOrNull { it.id == id }?.name ?: "?"
}

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class ExpenseDetailViewModel(
    private val expenseId: Long,
    private val repository: SplitMateRepository,
) : ViewModel() {
    val uiState: StateFlow<ExpenseDetailUiState> = repository.changes.mapLatest {
        val expense = repository.getExpense(expenseId)
        ExpenseDetailUiState(
            isLoading = false,
            expense = expense,
            members = expense?.let { repository.getMembers(it.groupId) }.orEmpty(),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ExpenseDetailUiState())

    fun delete(onDone: () -> Unit) {
        viewModelScope.launch {
            repository.deleteExpense(expenseId)
            onDone()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseDetailScreen(
    expenseId: Long,
    onBack: () -> Unit,
    onEdit: (groupId: Long) -> Unit,
    onDeleted: () -> Unit,
) {
    val viewModel = splitMateViewModel(key = "expense_detail_$expenseId") {
        ExpenseDetailViewModel(expenseId, it.repository)
    }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var confirmDelete by remember { mutableStateOf(false) }
    val expense = state.expense

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.title_expense_detail)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.action_back))
                    }
                },
                actions = {
                    if (expense != null) {
                        IconButton(onClick = { onEdit(expense.groupId) }) {
                            Icon(Icons.Default.Edit, stringResource(R.string.action_edit))
                        }
                        IconButton(onClick = { confirmDelete = true }) {
                            Icon(Icons.Default.Delete, stringResource(R.string.action_delete))
                        }
                    }
                },
            )
        },
    ) { padding ->
        when {
            state.isLoading -> LinearProgressIndicator(Modifier.fillMaxWidth().padding(padding))
            expense == null -> Text(
                stringResource(R.string.msg_expense_not_found),
                Modifier.padding(padding).padding(16.dp),
            )
            else -> LazyColumn(
                Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
            ) {
                item { ExpenseHeader(expense, state.memberName(expense.payerId)) }
                expense.receiptImageUri?.let { path ->
                    item {
                        val bitmap = remember(path) { runCatching { BitmapFactory.decodeFile(path) }.getOrNull() }
                        if (bitmap != null) {
                            Spacer(Modifier.height(12.dp))
                            Image(
                                bitmap = bitmap.asImageBitmap(),
                                contentDescription = stringResource(R.string.label_receipt),
                                contentScale = ContentScale.FillWidth,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 360.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                            )
                        }
                    }
                }
                item {
                    Spacer(Modifier.height(16.dp))
                    Text(stringResource(R.string.label_split_detail), style = MaterialTheme.typography.titleMedium)
                }
                items(expense.splits, key = { it.userId }) { s ->
                    val name = state.memberName(s.userId)
                    ListItem(
                        leadingContent = { MemberAvatar(name, s.userId) },
                        headlineContent = { Text(name) },
                        supportingContent = { Text("%.1f%%".format(s.owedShare * 100.0 / expense.amount)) },
                        trailingContent = {
                            Text(CurrencyFormatter.format(s.owedShare), fontWeight = FontWeight.SemiBold)
                        },
                    )
                }
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.confirm_delete_expense_title)) },
            text = { Text(stringResource(R.string.confirm_delete_expense_body)) },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; viewModel.delete(onDeleted) }) {
                    Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton({ confirmDelete = false }) { Text(stringResource(R.string.action_cancel)) }
            },
        )
    }
}

@Composable
private fun ExpenseHeader(expense: Expense, payerName: String) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("${expense.category.emoji} ${expense.category.label}", style = MaterialTheme.typography.labelLarge)
            Text(expense.title, style = MaterialTheme.typography.headlineSmall)
            Text(
                CurrencyFormatter.format(expense.amount),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.detail_payer, payerName))
            Text(stringResource(R.string.detail_date, DateUtils.formatDate(expense.expenseDate)))
            val splitLabel = stringResource(
                when (expense.splitType) {
                    SplitType.EQUAL -> R.string.split_equal
                    SplitType.PERCENTAGE -> R.string.split_percentage
                    SplitType.CUSTOM_AMOUNT -> R.string.split_custom
                }
            )
            Text(stringResource(R.string.detail_split_type, splitLabel))
        }
    }
}
