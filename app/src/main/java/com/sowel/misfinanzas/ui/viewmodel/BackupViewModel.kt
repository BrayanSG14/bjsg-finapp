package com.sowel.misfinanzas.ui.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sowel.misfinanzas.data.repository.BackupRepository
import kotlinx.coroutines.launch

class BackupViewModel(private val repository: BackupRepository) : ViewModel() {
    fun exportTo(context: Context, uri: Uri, onDone: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                repository.exportToUri(context, uri)
                onDone(true)
            } catch (e: Exception) {
                onDone(false)
            }
        }
    }

    fun importFrom(context: Context, uri: Uri, onDone: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                repository.importFromUri(context, uri)
                onDone(true)
            } catch (e: Exception) {
                onDone(false)
            }
        }
    }
}

class BackupViewModelFactory(private val repository: BackupRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return BackupViewModel(repository) as T
    }
}