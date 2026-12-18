package com.nhom10.splitmate.ui.screens.addexpense

import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nhom10.splitmate.R
import com.nhom10.splitmate.domain.logic.SplitCalculator
import com.nhom10.splitmate.domain.model.Category
import com.nhom10.splitmate.domain.model.SplitType
import com.nhom10.splitmate.ui.components.MemberAvatar
import com.nhom10.splitmate.ui.components.MoneyTextField
import com.nhom10.splitmate.ui.components.splitMateViewModel
import com.nhom10.splitmate.util.CurrencyFormatter
import com.nhom10.splitmate.util.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseScreen(
    groupId: Long,
    expenseId: Long?,
    onBack: () -> Unit,
    onSaved: (Long) -> Unit,
) {
    val viewModel = splitMateViewModel(key = "expense_${groupId}_${expenseId ?: 0}") {
        AddExpenseViewModel(groupId, expenseId, it.repository, it.imageStorage)
    }
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showDiscard by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let(viewModel::onReceiptPicked)
    }
    val tryBack = { if (state.isDirty) showDiscard = true else onBack() }
    BackHandler(onBack = tryBack)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            if (state.isEditing) R.string.title_edit_expense else R.string.title_add_expense
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = tryBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.action_back))
                    }
                },
            )
        },
        bottomBar = {
            Column(Modifier.imePadding().padding(16.dp)) {
                state.error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(4.dp))
                }
                Button(
                    onClick = { viewModel.save(onSaved) },
                    enabled = !state.isSaving && !state.isLoading,
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(stringResource(R.string.action_save)) }
            }
        },
    ) { padding ->
        if (state.isLoading) {
            LinearProgressIndicator(Modifier.fillMaxWidth().padding(padding))
            return@Scaffold
        }
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = state.title,
                onValueChange = viewModel::onTitleChange,
                label = { Text(stringResource(R.string.label_expense_title)) },
                placeholder = { Text(stringResource(R.string.placeholder_expense_title)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            MoneyTextField(
                value = state.amountText,
                onValueChange = viewModel::onAmountChange,
                label = stringResource(R.string.label_amount),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedButton(onClick = { showDatePicker = true }) {
                Icon(Icons.Default.DateRange, null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.label_date, DateUtils.formatDate(state.expenseDate)))
            }

            SectionTitle(stringResource(R.string.label_payer))
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                state.members.forEach { m ->
                    FilterChip(
                        selected = state.payerId == m.id,
                        onClick = { viewModel.onPayerChange(m.id) },
                        label = { Text(m.name) },
                        leadingIcon = { MemberAvatar(m.name, m.id, 24.dp) },
                    )
                }
            }

            SectionTitle(stringResource(R.string.label_category))
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Category.entries.forEach { c ->
                    FilterChip(
                        selected = state.category == c,
                        onClick = { viewModel.onCategoryChange(c) },
                        label = { Text("${c.emoji} ${c.label}") },
                    )
                }
            }

            SectionTitle(stringResource(R.string.label_receipt))
            ReceiptPicker(
                path = state.receiptImagePath,
                onPick = {
                    pickImage.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                onRemove = viewModel::removeReceipt,
            )

            SectionTitle(stringResource(R.string.label_split_type))
            SplitTypeSelector(state.splitType, viewModel::onSplitTypeChange)
            SplitEditor(state, viewModel)
            Spacer(Modifier.height(24.dp))
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = state.expenseDate)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let(viewModel::onDateChange)
                    showDatePicker = false
                }) { Text(stringResource(R.string.action_ok)) }
            },
            dismissButton = {
                TextButton({ showDatePicker = false }) { Text(stringResource(R.string.action_cancel)) }
            },
        ) { DatePicker(pickerState) }
    }
    if (showDiscard) {
        AlertDialog(
            onDismissRequest = { showDiscard = false },
            title = { Text(stringResource(R.string.confirm_discard_title)) },
            text = { Text(stringResource(R.string.confirm_discard_body)) },
            confirmButton = {
                TextButton(onClick = { showDiscard = false; onBack() }) {
                    Text(stringResource(R.string.action_discard))
                }
            },
            dismissButton = {
                TextButton({ showDiscard = false }) { Text(stringResource(R.string.action_keep_editing)) }
            },
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SplitTypeSelector(selected: SplitType, onSelect: (SplitType) -> Unit) {
    val types = listOf(
        SplitType.EQUAL to R.string.split_equal,
        SplitType.PERCENTAGE to R.string.split_percentage,
        SplitType.CUSTOM_AMOUNT to R.string.split_custom,
    )
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        types.forEachIndexed { index, (type, label) ->
            SegmentedButton(
                selected = selected == type,
                onClick = { onSelect(type) },
                shape = SegmentedButtonDefaults.itemShape(index, types.size),
            ) { Text(stringResource(label)) }
        }
    }
}

@Composable
private fun ReceiptPicker(path: String?, onPick: () -> Unit, onRemove: () -> Unit) {
    val bitmap = remember(path) { path?.let { runCatching { BitmapFactory.decodeFile(it) }.getOrNull() } }
    if (bitmap == null) {
        OutlinedButton(onClick = onPick) { Text("📷  " + stringResource(R.string.action_pick_receipt)) }
    } else {
        Column {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = stringResource(R.string.label_receipt),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(12.dp)),
            )
            Row {
                TextButton(onClick = onPick) { Text(stringResource(R.string.action_change_receipt)) }
                TextButton(onClick = onRemove) { Text(stringResource(R.string.action_remove_receipt)) }
            }
        }
    }
}

@Composable
private fun SplitEditor(state: AddExpenseUiState, viewModel: AddExpenseViewModel) {
    val shares = state.previewShares
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        state.members.forEach { m ->
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                if (state.splitType == SplitType.EQUAL) {
                    Checkbox(
                        checked = m.id in state.selectedMemberIds,
                        onCheckedChange = { viewModel.toggleMember(m.id) },
                    )
                }
                MemberAvatar(m.name, m.id, 32.dp)
                Spacer(Modifier.width(8.dp))
                Text(m.name, Modifier.weight(1f))
                when (state.splitType) {
                    SplitType.EQUAL ->
                        Text(CurrencyFormatter.format(shares[m.id] ?: 0L), fontWeight = FontWeight.Medium)
                    SplitType.PERCENTAGE -> {
                        OutlinedTextField(
                            value = state.percentInputs[m.id] ?: "",
                            onValueChange = { viewModel.onPercentChange(m.id, it) },
                            suffix = { Text("%") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.width(100.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            CurrencyFormatter.format(shares[m.id] ?: 0L),
                            modifier = Modifier.width(96.dp),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    SplitType.CUSTOM_AMOUNT -> MoneyTextField(
                        value = state.customInputs[m.id] ?: "",
                        onValueChange = { viewModel.onCustomChange(m.id, it) },
                        label = "",
                        modifier = Modifier.width(160.dp),
                    )
                }
            }
        }
        HorizontalDivider()
        val summary = if (state.splitType == SplitType.PERCENTAGE) {
            stringResource(
                R.string.split_summary_percent, "%.1f".format(state.percentTotal),
                CurrencyFormatter.format(state.allocatedTotal), CurrencyFormatter.format(state.amount)
            )
        } else {
            stringResource(
                R.string.split_summary_amount,
                CurrencyFormatter.format(state.allocatedTotal), CurrencyFormatter.format(state.amount)
            )
        }
        val ok = state.splitResult is SplitCalculator.Result.Success
        Text(
            summary,
            color = if (ok) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
