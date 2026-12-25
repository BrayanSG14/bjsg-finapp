package com.sowel.misfinanzas.data.repository

import com.sowel.misfinanzas.data.local.AccountDao
import com.sowel.misfinanzas.data.local.AccountEntity
import kotlinx.coroutines.flow.Flow

class AccountRepository(private val dao: AccountDao) {
    fun getAllAccounts(workspaceId: Long): Flow<List<AccountEntity>> = dao.getAllAccounts(workspaceId)
    fun getAccountById(id: Long): Flow<AccountEntity?> = dao.getAccountById(id)
    fun getTotalBalanceCents(workspaceId: Long): Flow<Long?> = dao.getTotalBalanceCents(workspaceId)
    suspend fun insert(account: AccountEntity): Long = dao.insert(account)
    suspend fun update(account: AccountEntity) = dao.update(account)
    suspend fun delete(account: AccountEntity) = dao.delete(account)
}