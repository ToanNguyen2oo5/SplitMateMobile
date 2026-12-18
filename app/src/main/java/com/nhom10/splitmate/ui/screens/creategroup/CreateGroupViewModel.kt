package com.nhom10.splitmate.ui.screens.creategroup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nhom10.splitmate.domain.repository.SplitMateRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CreateGroupUiState(
    val title: String = "",
    val description: String = "",
    val memberInput: String = "",
    val memberNames: List<String> = emptyList(),
    val myName: String = "",
    val isSaving: Boolean = false,
    val error: String? = null,
) {
    val canSave: Boolean get() = title.isNotBlank() && !isSaving
}

class CreateGroupViewModel(private val repository: SplitMateRepository) : ViewModel() {
    private val _state = MutableStateFlow(CreateGroupUiState())
    val state: StateFlow<CreateGroupUiState> = _state.asStateFlow()

    fun loadMe(defaultName: String) = viewModelScope.launch {
        val me = repository.getOrCreateCurrentUser(defaultName)
        _state.update { it.copy(myName = me.name) }
    }

    fun onTitleChange(v: String) = _state.update { it.copy(title = v, error = null) }
    fun onDescriptionChange(v: String) = _state.update { it.copy(description = v) }
    fun onMemberInputChange(v: String) = _state.update { it.copy(memberInput = v) }

    fun addMember() = _state.update { s ->
        val name = s.memberInput.trim()
        when {
            name.isEmpty() -> s
            s.memberNames.any { it.equals(name, ignoreCase = true) } ->
                s.copy(error = "Tên \"$name\" đã có trong danh sách")
            else -> s.copy(memberNames = s.memberNames + name, memberInput = "", error = null)
        }
    }

    fun removeMember(name: String) = _state.update { it.copy(memberNames = it.memberNames - name) }

    fun save(onCreated: (Long) -> Unit) {
        val s = _state.value
        if (s.title.isBlank()) {
            _state.update { it.copy(error = "Vui lòng nhập tên nhóm") }
            return
        }
        val pending = s.memberInput.trim()
        val names = if (pending.isNotEmpty() && pending !in s.memberNames) s.memberNames + pending else s.memberNames
        _state.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            runCatching {
                repository.createGroup(s.title, s.description.ifBlank { null }, names)
            }.onSuccess(onCreated).onFailure { e ->
                _state.update { it.copy(isSaving = false, error = "Lưu nhóm thất bại: ${e.message}") }
            }
        }
    }
}
