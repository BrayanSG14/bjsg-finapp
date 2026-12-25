package com.sowel.misfinanzas.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sowel.misfinanzas.data.local.WorkspaceEntity
import com.sowel.misfinanzas.data.local.WorkspaceType
import com.sowel.misfinanzas.data.repository.WorkspaceRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class WorkspaceViewModel(private val repository: WorkspaceRepository) : ViewModel() {

    val workspaces: StateFlow<List<WorkspaceEntity>> = repository.getAllWorkspaces()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    var selectedWorkspace by mutableStateOf<WorkspaceEntity?>(null)
        private set

    init {
        viewModelScope.launch {
            workspaces.collect { list ->
                if (selectedWorkspace == null && list.isNotEmpty()) {
                    selectedWorkspace = list.firstOrNull { it.type == WorkspaceType.PERSONAL } ?: list.first()
                }
            }
        }
    }

    fun selectWorkspace(workspace: WorkspaceEntity) {
        selectedWorkspace = workspace
    }
}

class WorkspaceViewModelFactory(private val repository: WorkspaceRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return WorkspaceViewModel(repository) as T
    }
}