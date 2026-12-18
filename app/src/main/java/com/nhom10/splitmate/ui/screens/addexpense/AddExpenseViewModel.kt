package com.nhom10.splitmate.ui.screens.addexpense

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nhom10.splitmate.data.storage.ImageStorageHelper
import com.nhom10.splitmate.domain.logic.SplitCalculator
import com.nhom10.splitmate.domain.model.Category
import com.nhom10.splitmate.domain.model.Expense
import com.nhom10.splitmate.domain.model.ExpenseSplit
import com.nhom10.splitmate.domain.model.Member
import com.nhom10.splitmate.domain.model.SplitType
import com.nhom10.splitmate.domain.repository.SplitMateRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

data class AddExpenseUiState(
    val isLoading: Boolean = true,
    val isEditing: Boolean = false,
    val members: List<Member> = emptyList(),
    val title: String = "",
    val amountText: String = "",
    val payerId: Long? = null,
    val category: Category = Category.FOOD,
    val expenseDate: Long = System.currentTimeMillis(),
    val receiptImagePath: String? = null,
    val splitType: SplitType = SplitType.EQUAL,
    val selectedMemberIds: Set<Long> = emptySet(),
    val percentInputs: Map<Long, String> = emptyMap(),
    val customInputs: Map<Long, String> = emptyMap(),
    val isDirty: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null,
) {
    val amount: Long get() = amountText.toLongOrNull() ?: 0L

    /** Kết quả chia tiền cập nhật tức thì theo dữ liệu đang nhập. */
    val splitResult: SplitCalculator.Result
        get() = SplitCalculator.calculate(
            type = splitType,
            amount = amount,
            selectedMemberIds = members.map { it.id }.filter { it in selectedMemberIds },
            percentages = percentInputs.mapValues { (_, v) -> parsePercent(v) },
            customAmounts = customInputs.mapValues { (_, v) -> v.toLongOrNull() ?: 0L },
        )

    val previewShares: Map<Long, Long>
        get() = (splitResult as? SplitCalculator.Result.Success)?.splits
            ?.associate { it.userId to it.owedShare }.orEmpty()

    val allocatedTotal: Long
        get() = when (splitType) {
            SplitType.CUSTOM_AMOUNT -> customInputs.values.sumOf { it.toLongOrNull() ?: 0L }
            else -> previewShares.values.sum()
        }

    val percentTotal: Double get() = percentInputs.values.sumOf { parsePercent(it) }

    companion object {
        fun parsePercent(v: String): Double = v.replace(',', '.').toDoubleOrNull() ?: 0.0
        fun formatPercent(v: Double): String =
            "%.2f".format(Locale.US, v).trimEnd('0').trimEnd('.')
    }
}

class AddExpenseViewModel(
    private val groupId: Long,
    private val expenseId: Long?,
    private val repository: SplitMateRepository,
    private val imageStorage: ImageStorageHelper,
) : ViewModel() {

    private val _state = MutableStateFlow(AddExpenseUiState())
    val state: StateFlow<AddExpenseUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val members = repository.getMembers(groupId)
            val myId = repository.currentUserId()
            val existing = expenseId?.let { repository.getExpense(it) }
            _state.value = if (existing != null) {
                val shares = existing.splits.associate { it.userId to it.owedShare }
                AddExpenseUiState(
                    isLoading = false,
                    isEditing = true,
                    members = members,
                    title = existing.title,
                    amountText = existing.amount.toString(),
                    payerId = existing.payerId,
                    category = existing.category,
                    expenseDate = existing.expenseDate,
                    receiptImagePath = existing.receiptImageUri,
                    splitType = existing.splitType,
                    selectedMemberIds = shares.keys,
                    percentInputs = shares.mapValues { (_, v) ->
                        AddExpenseUiState.formatPercent(v * 100.0 / existing.amount)
                    },
                    customInputs = shares.mapValues { (_, v) -> v.toString() },
                )
            } else {
                AddExpenseUiState(
                    isLoading = false,
                    members = members,
                    payerId = members.firstOrNull { it.id == myId }?.id ?: members.firstOrNull()?.id,
                    selectedMemberIds = members.map { it.id }.toSet(),
                )
            }
        }
    }

    private fun edit(block: (AddExpenseUiState) -> AddExpenseUiState) =
        _state.update { block(it).copy(isDirty = true, error = null) }

    fun onTitleChange(v: String) = edit { it.copy(title = v) }
    fun onAmountChange(v: String) = edit { it.copy(amountText = v.trimStart('0')) }
    fun onPayerChange(id: Long) = edit { it.copy(payerId = id) }
    fun onCategoryChange(c: Category) = edit { it.copy(category = c) }
    fun onDateChange(millis: Long) = edit { it.copy(expenseDate = millis) }

    fun onSplitTypeChange(t: SplitType) = edit { s ->
        if (t == SplitType.PERCENTAGE && s.percentInputs.values.all { it.isBlank() }) {
            // Gợi ý chia đều theo phần trăm cho các thành viên đang được chọn.
            val ids = s.members.map { it.id }.filter { it in s.selectedMemberIds }
                .ifEmpty { s.members.map { it.id } }
            val each = if (ids.isEmpty()) 0.0 else 100.0 / ids.size
            s.copy(splitType = t, percentInputs = ids.associateWith { AddExpenseUiState.formatPercent(each) })
        } else {
            s.copy(splitType = t)
        }
    }

    fun toggleMember(id: Long) = edit { s ->
        s.copy(
            selectedMemberIds = if (id in s.selectedMemberIds) s.selectedMemberIds - id
            else s.selectedMemberIds + id
        )
    }

    fun onPercentChange(id: Long, v: String) = edit {
        it.copy(percentInputs = it.percentInputs + (id to v.filter { c -> c.isDigit() || c == '.' || c == ',' }))
    }

    fun onCustomChange(id: Long, v: String) = edit { it.copy(customInputs = it.customInputs + (id to v)) }

    fun onReceiptPicked(uri: Uri) {
        viewModelScope.launch {
            val path = withContext(Dispatchers.IO) { imageStorage.saveReceipt(uri) }
            if (path == null) _state.update { it.copy(error = "Không thể lưu ảnh hóa đơn") }
            else edit { it.copy(receiptImagePath = path) }
        }
    }

    fun removeReceipt() = edit { it.copy(receiptImagePath = null) }

    fun save(onSaved: (Long) -> Unit) {
        val s = _state.value
        val result = s.splitResult
        val error = when {
            s.title.isBlank() -> "Vui lòng nhập nội dung khoản chi"
            s.amount <= 0 -> "Số tiền phải lớn hơn 0"
            s.payerId == null -> "Vui lòng chọn người trả"
            result is SplitCalculator.Result.Error -> result.message
            else -> null
        }
        if (error != null) {
            _state.update { it.copy(error = error) }
            return
        }
        val splits: List<ExpenseSplit> = (result as SplitCalculator.Result.Success).splits
        _state.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            runCatching {
                repository.saveExpense(
                    Expense(
                        id = expenseId ?: 0L,
                        groupId = groupId,
                        payerId = s.payerId!!,
                        title = s.title,
                        amount = s.amount,
                        category = s.category,
                        splitType = s.splitType,
                        receiptImageUri = s.receiptImagePath,
                        expenseDate = s.expenseDate,
                        splits = splits,
                    )
                )
            }.onSuccess { id ->
                _state.update { it.copy(isSaving = false, isDirty = false) }
                onSaved(id)
            }.onFailure { e ->
                _state.update { it.copy(isSaving = false, error = "Lưu thất bại: ${e.message}") }
            }
        }
    }
}
