package com.sowel.misfinanzas.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import com.sowel.misfinanzas.data.local.entity.AccountEntity
import com.sowel.misfinanzas.data.local.entity.AccountWithBalance

/** Cuentas con el saldo derivado. La misma regla está en `MovementEntity.effectOn`. */
private const val SELECT_WITH_BALANCE = """
    SELECT accounts.*,
        accounts.openingBalanceCents
        + COALESCE((
            SELECT SUM(CASE movements.type
                WHEN 'INGRESO' THEN movements.amountCents
                WHEN 'AJUSTE' THEN movements.amountCents
                ELSE -movements.amountCents END)
            FROM movements WHERE movements.accountId = accounts.id
        ), 0)
        + COALESCE((
            SELECT SUM(movements.amountCents)
            FROM movements
            WHERE movements.destinationAccountId = accounts.id AND movements.type = 'TRANSFERENCIA'
        ), 0) AS balanceCents
    FROM accounts
"""

@Dao
interface AccountDao {
    @Query("$SELECT_WITH_BALANCE WHERE workspaceId = :workspaceId AND isArchived = 0 ORDER BY name ASC")
    fun getActiveAccounts(workspaceId: Long): Flow<List<AccountWithBalance>>

    @Query("$SELECT_WITH_BALANCE WHERE id = :accountId")
    fun getAccountById(accountId: Long): Flow<AccountWithBalance?>

    @Query("$SELECT_WITH_BALANCE WHERE id = :accountId")
    suspend fun getAccountByIdOnce(accountId: Long): AccountWithBalance?

    /** Cuentas activas de todos los espacios que todavía tienen un tipo anterior a la versión 4. */
    @Query("$SELECT_WITH_BALANCE WHERE type IN ('TARJETA', 'CREDITO') AND isArchived = 0 ORDER BY name ASC")
    fun getUnclassifiedAccounts(): Flow<List<AccountWithBalance>>

    /** Incluye las archivadas: sirve para nombrar las cuentas del historial. */
    @Query("SELECT * FROM accounts WHERE workspaceId = :workspaceId")
    fun getAccountsIncludingArchived(workspaceId: Long): Flow<List<AccountEntity>>

    @Query("SELECT * FROM accounts")
    suspend fun getAllAccountsOnce(): List<AccountEntity>

    /** Patrimonio: las deudas tienen saldo negativo y por eso restan. */
    @Query("SELECT SUM(balanceCents) FROM ($SELECT_WITH_BALANCE WHERE workspaceId = :workspaceId AND isArchived = 0)")
    fun getTotalBalanceCents(workspaceId: Long): Flow<Long?>

    @Query("UPDATE accounts SET isArchived = 1 WHERE id = :accountId")
    suspend fun archive(accountId: Long)

    @Query("DELETE FROM accounts")
    suspend fun deleteAll()

    @Insert
    suspend fun insert(account: AccountEntity): Long

    @Update
    suspend fun update(account: AccountEntity)
}
