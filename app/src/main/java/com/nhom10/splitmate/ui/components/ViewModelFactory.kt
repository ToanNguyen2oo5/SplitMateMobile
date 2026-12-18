package com.nhom10.splitmate.ui.components

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.nhom10.splitmate.SplitMateApplication

/** Tạo ViewModel kèm các phụ thuộc lấy từ [SplitMateApplication]. */
@Composable
inline fun <reified VM : ViewModel> splitMateViewModel(
    key: String? = null,
    crossinline create: (SplitMateApplication) -> VM,
): VM = viewModel(
    key = key,
    factory = viewModelFactory {
        initializer { create(this[APPLICATION_KEY] as SplitMateApplication) }
    }
)
