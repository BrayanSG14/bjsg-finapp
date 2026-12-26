package com.sowel.misfinanzas.ui.feature.movements

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sowel.misfinanzas.data.local.entity.MovementEntity
import com.sowel.misfinanzas.data.repository.MovementRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

private const val DRAFT_KEY = "movementDraft"

class MovementViewModel(
    private val repository: MovementRepository,
    private val savedState: SavedStateHandle
) : ViewModel() {

    // Borrador del formulario. Vive en SavedStateHandle: sobrevive a la rotación, al bloqueo y a
    // que Android cierre el proceso.
    var draft by mutableStateOf(savedState.get<MovementDraft>(DRAFT_KEY))
        private set

    /** El movimiento que se está editando; null si es nuevo o todavía no carga. */
    var original by mutableStateOf<MovementEntity?>(null)
        private set

    /** El formulario ya se puede cerrar. */
    var isFormDone by mutableStateOf(false)
        private set

    var isSaving by mutableStateOf(false)
        private set

    private var isFormOpen = false

    /**
     * [movementId] es null para un movimiento nuevo, que puede empezar con [accountId] ya elegida.
     * Solo la primera llamada tiene efecto.
     */
    fun openForm(movementId: Long?, accountId: Long? = null) {
        if (isFormOpen) return
        isFormOpen = true
        if (movementId == null) {
            if (draft == null) {
                updateDraft(MovementDraft(date = System.currentTimeMillis(), accountId = accountId))
            }
            return
        }
        viewModelScope.launch {
            val movement = repository.getMovementById(movementId)
            if (movement == null) {
                isFormDone = true
            } else {
                original = movement
                if (draft == null) updateDraft(movement.toDraft())
            }
        }
    }

    fun updateDraft(newDraft: MovementDraft) {
        draft = newDraft
        savedState[DRAFT_KEY] = newDraft
    }

    /** Guarda el borrador, ya validado con [MovementDraft.isValid]. */
    fun saveDraft(workspaceId: Long, movementId: Long?) {
        // Sin el original todavía, guardar una edición crearía un movimiento duplicado.
        if (isSaving || (movementId != null && original == null)) return
        val movement = draft?.toMovement(workspaceId, original) ?: return
        isSaving = true
        val onDone = { isFormDone = true }
        if (movementId == null) addMovement(movement, onDone) else updateMovement(movement, onDone)
    }
    fun movementsForWorkspace(workspaceId: Long): Flow<List<MovementEntity>> =
        repository.getAllMovements(workspaceId)

    fun movementsForAccount(accountId: Long): Flow<List<MovementEntity>> =
        repository.getMovementsByAccount(accountId)

    fun addMovement(movement: MovementEntity, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.insertMovement(movement)
            onDone()
        }
    }

    fun updateMovement(movement: MovementEntity, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.updateMovement(movement)
            onDone()
        }
    }

    fun deleteMovement(movement: MovementEntity, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.deleteMovement(movement.id)
            onDone()
        }
    }
}
