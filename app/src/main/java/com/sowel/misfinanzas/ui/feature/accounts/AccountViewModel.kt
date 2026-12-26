package com.sowel.misfinanzas.ui.feature.accounts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sowel.misfinanzas.data.local.entity.AccountEntity
import com.sowel.misfinanzas.data.local.entity.AccountWithBalance
import com.sowel.misfinanzas.data.repository.AccountRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class AccountViewModel(private val repository: AccountRepository) : ViewModel() {
    fun accountsForWorkspace(workspaceId: Long): Flow<List<AccountWithBalance>> =
        repository.getAllAccounts(workspaceId)

    fun accountsIncludingArchived(workspaceId: Long): Flow<List<AccountEntity>> =
        repository.getAccountsIncludingArchived(workspaceId)

    fun accountById(accountId: Long): Flow<AccountWithBalance?> =
        repository.getAccountById(accountId)

    fun totalBalanceForWorkspace(workspaceId: Long): Flow<Long?> =
        repository.getTotalBalanceCents(workspaceId)

    fun addAccount(account: AccountEntity, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.insert(account)
            onDone()
        }
    }

    /** [targetBalanceCents] es null cuando el usuario no tocó el saldo. */
    fun updateAccount(account: AccountEntity, targetBalanceCents: Long?, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.update(account, targetBalanceCents)
            onDone()
        }
    }

    fun archiveAccount(accountId: Long, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.archive(accountId)
            onDone()
        }
    }
}
