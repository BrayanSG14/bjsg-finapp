package com.sowel.misfinanzas.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sowel.misfinanzas.data.local.AccountEntity
import com.sowel.misfinanzas.data.repository.AccountRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class AccountViewModel(private val repository: AccountRepository) : ViewModel() {
    fun accountsForWorkspace(workspaceId: Long): Flow<List<AccountEntity>> =
        repository.getAllAccounts(workspaceId)

    fun accountById(accountId: Long): Flow<AccountEntity?> =
        repository.getAccountById(accountId)

    fun totalBalanceForWorkspace(workspaceId: Long): Flow<Long?> =
        repository.getTotalBalanceCents(workspaceId)

    fun addAccount(account: AccountEntity, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.insert(account)
            onDone()
        }
    }

    fun updateAccount(account: AccountEntity, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.update(account)
            onDone()
        }
    }

    fun deleteAccount(account: AccountEntity, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.delete(account)
            onDone()
        }
    }
}

class AccountViewModelFactory(private val repository: AccountRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return AccountViewModel(repository) as T
    }
}