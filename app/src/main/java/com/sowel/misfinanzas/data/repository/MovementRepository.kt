package com.sowel.misfinanzas.data.repository

import androidx.room.withTransaction
import com.sowel.misfinanzas.data.local.AppDatabase
import com.sowel.misfinanzas.data.local.CategorySpending
import com.sowel.misfinanzas.data.local.MonthlySpending
import com.sowel.misfinanzas.data.local.MovementEntity
import com.sowel.misfinanzas.data.local.MovementType
import kotlinx.coroutines.flow.Flow

class MovementRepository(private val database: AppDatabase) {
    private val movementDao = database.movementDao()
    private val accountDao = database.accountDao()

    fun getAllMovements(workspaceId: Long): Flow<List<MovementEntity>> = movementDao.getAllMovements(workspaceId)
    fun getMovementsByAccount(accountId: Long): Flow<List<MovementEntity>> = movementDao.getMovementsByAccount(accountId)
    fun getMovementsByDateRange(workspaceId: Long, start: Long, end: Long): Flow<List<MovementEntity>> = movementDao.getMovementsByDateRange(workspaceId, start, end)
    fun getCategorySpending(workspaceId: Long, start: Long, end: Long): Flow<List<CategorySpending>> = movementDao.getCategorySpending(workspaceId, start, end)
    fun getTotalByType(workspaceId: Long, type: MovementType, start: Long, end: Long): Flow<Long?> = movementDao.getTotalByType(workspaceId, type, start, end)
    fun getMonthlySpending(workspaceId: Long, months: Int): Flow<List<MonthlySpending>> = movementDao.getMonthlySpending(workspaceId, months)

    suspend fun insertMovement(movement: MovementEntity) {
        database.withTransaction {
            movementDao.insert(movement)
            applyBalanceEffect(movement, reverse = false)
        }
    }

    suspend fun deleteMovement(movement: MovementEntity) {
        database.withTransaction {
            movementDao.delete(movement)
            applyBalanceEffect(movement, reverse = true)
        }
    }

    private suspend fun applyBalanceEffect(movement: MovementEntity, reverse: Boolean) {
        val sign = if (reverse) -1 else 1
        when (movement.type) {
            MovementType.INGRESO -> adjustBalance(movement.accountId, sign * movement.amountCents)
            MovementType.GASTO -> adjustBalance(movement.accountId, -sign * movement.amountCents)
            MovementType.TRANSFERENCIA -> {
                adjustBalance(movement.accountId, -sign * movement.amountCents)
                movement.destinationAccountId?.let { adjustBalance(it, sign * movement.amountCents) }
            }
        }
    }

    private suspend fun adjustBalance(accountId: Long, deltaCents: Long) {
        val account = accountDao.getAccountByIdOnce(accountId) ?: return
        accountDao.update(account.copy(balanceCents = account.balanceCents + deltaCents))
    }
}