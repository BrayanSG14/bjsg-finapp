package com.sowel.misfinanzas.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sowel.misfinanzas.data.local.CategorySpending
import com.sowel.misfinanzas.data.local.MonthlySpending
import com.sowel.misfinanzas.data.local.MovementEntity
import com.sowel.misfinanzas.data.repository.MovementRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class MovementViewModel(private val repository: MovementRepository) : ViewModel() {
    fun movementsForWorkspace(workspaceId: Long): Flow<List<MovementEntity>> =
        repository.getAllMovements(workspaceId)

    fun movementsForAccount(accountId: Long): Flow<List<MovementEntity>> =
        repository.getMovementsByAccount(accountId)

    fun categorySpending(workspaceId: Long, start: Long, end: Long): Flow<List<CategorySpending>> =
        repository.getCategorySpending(workspaceId, start, end)

    fun monthlySpending(workspaceId: Long, months: Int): Flow<List<MonthlySpending>> =
        repository.getMonthlySpending(workspaceId, months)

    fun addMovement(movement: MovementEntity, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.insertMovement(movement)
            onDone()
        }
    }

    fun deleteMovement(movement: MovementEntity, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.deleteMovement(movement)
            onDone()
        }
    }
}

class MovementViewModelFactory(private val repository: MovementRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return MovementViewModel(repository) as T
    }
}