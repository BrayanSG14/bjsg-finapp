package com.sowel.misfinanzas.ui.navigation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sowel.misfinanzas.data.local.entity.WorkspaceEntity
import com.sowel.misfinanzas.data.local.entity.WorkspaceType
import com.sowel.misfinanzas.data.repository.PreferencesRepository
import com.sowel.misfinanzas.data.repository.WorkspaceRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * El espacio que se muestra. Con varios espacios activos es el último elegido; sin ellos, siempre
 * el personal.
 */
internal fun resolveWorkspace(
    workspaces: List<WorkspaceEntity>,
    multiSpace: Boolean,
    savedId: Long?
): WorkspaceEntity? =
    workspaces.firstOrNull { multiSpace && it.id == savedId }
        ?: workspaces.firstOrNull { it.type == WorkspaceType.PERSONAL }
        ?: workspaces.firstOrNull()

class WorkspaceViewModel(
    private val repository: WorkspaceRepository,
    private val preferences: PreferencesRepository
) : ViewModel() {

    val workspaces: StateFlow<List<WorkspaceEntity>> = repository.getAllWorkspaces()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val multiSpaceEnabled: StateFlow<Boolean> = preferences.multiSpaceEnabled
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    /** null mientras cargan los espacios y las preferencias: así no se enseña uno por otro. */
    var selectedWorkspace by mutableStateOf<WorkspaceEntity?>(null)
        private set

    init {
        viewModelScope.launch {
            // Se revalida en cada cambio: restaurar un respaldo puede cambiar o quitar el espacio
            // seleccionado.
            combine(
                workspaces,
                preferences.multiSpaceEnabled,
                preferences.selectedWorkspaceId,
                ::resolveWorkspace
            ).collect { selectedWorkspace = it }
        }
    }

    fun selectWorkspace(workspace: WorkspaceEntity) {
        selectedWorkspace = workspace
        viewModelScope.launch { preferences.setSelectedWorkspaceId(workspace.id) }
    }
}
