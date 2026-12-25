package com.sowel.misfinanzas.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sowel.misfinanzas.data.local.AccountEntity
import com.sowel.misfinanzas.data.repository.AccountRepository
import com.sowel.misfinanzas.domain.model.YieldCalculator
import com.sowel.misfinanzas.domain.model.YieldProjection
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class YieldViewModel(private val repository: AccountRepository) : ViewModel() {
    fun projectionForWorkspace(workspaceId: Long): StateFlow<YieldProjection?> =
        repository.getAllAccounts(workspaceId)
            .map { accounts -> YieldCalculator.calculate(accounts) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun accountsForWorkspace(workspaceId: Long): Flow<List<AccountEntity>> =
        repository.getAllAccounts(workspaceId)
}

class YieldViewModelFactory(private val repository: AccountRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return YieldViewModel(repository) as T
    }
}