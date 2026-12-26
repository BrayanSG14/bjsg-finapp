package com.sowel.misfinanzas.data.repository

import androidx.room.withTransaction
import com.sowel.misfinanzas.data.local.AppDatabase
import com.sowel.misfinanzas.data.local.entity.AccountEntity
import com.sowel.misfinanzas.data.local.entity.AccountWithBalance
import com.sowel.misfinanzas.data.local.entity.MovementEntity
import com.sowel.misfinanzas.data.local.entity.MovementType
import kotlinx.coroutines.flow.Flow

class AccountRepository(private val database: AppDatabase) {
    private val accountDao = database.accountDao()
    private val movementDao = database.movementDao()

    /** Cuentas sin archivar, con su saldo actual. */
    fun getAllAccounts(workspaceId: Long): Flow<List<AccountWithBalance>> = accountDao.getActiveAccounts(workspaceId)
    fun getAccountsIncludingArchived(workspaceId: Long): Flow<List<AccountEntity>> = accountDao.getAccountsIncludingArchived(workspaceId)
    fun getAccountById(id: Long): Flow<AccountWithBalance?> = accountDao.getAccountById(id)
    fun getTotalBalanceCents(workspaceId: Long): Flow<Long?> = accountDao.getTotalBalanceCents(workspaceId)
    suspend fun insert(account: AccountEntity): Long = accountDao.insert(account)

    /**
     * Guarda los datos de la cuenta. El saldo no se sobrescribe: si [targetBalanceCents] difiere
     * del actual, la diferencia queda en el historial como un movimiento `AJUSTE`.
     */
    suspend fun update(account: AccountEntity, targetBalanceCents: Long?) {
        database.withTransaction {
            val current = accountDao.getAccountByIdOnce(account.id) ?: return@withTransaction
            accountDao.update(
                account.copy(
                    workspaceId = current.account.workspaceId,
                    openingBalanceCents = current.account.openingBalanceCents,
                    isArchived = current.account.isArchived
                )
            )
            val delta = targetBalanceCents?.let { it - current.balanceCents } ?: 0L
            if (delta != 0L) {
                movementDao.insert(
                    MovementEntity(
                        workspaceId = current.account.workspaceId,
                        type = MovementType.AJUSTE,
                        accountId = account.id,
                        amountCents = delta,
                        date = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    fun getUnclassifiedAccounts(): Flow<List<AccountWithBalance>> = accountDao.getUnclassifiedAccounts()

    suspend fun archive(accountId: Long) = accountDao.archive(accountId)
}
