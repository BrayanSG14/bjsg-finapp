package com.sowel.misfinanzas.data.repository

import androidx.room.withTransaction
import com.sowel.misfinanzas.data.local.AppDatabase
import com.sowel.misfinanzas.data.local.dao.CategorySpending
import com.sowel.misfinanzas.core.time.MonthRange
import com.sowel.misfinanzas.data.local.dao.MonthlyTotal
import com.sowel.misfinanzas.data.local.entity.MovementEntity
import com.sowel.misfinanzas.data.local.entity.MovementType
import kotlinx.coroutines.flow.Flow

class MovementRepository(private val database: AppDatabase) {
    private val movementDao = database.movementDao()
    private val planDao = database.planDao()

    fun getAllMovements(workspaceId: Long): Flow<List<MovementEntity>> = movementDao.getAllMovements(workspaceId)
    fun getMovementsByAccount(accountId: Long): Flow<List<MovementEntity>> = movementDao.getMovementsByAccount(accountId)
    fun getCategorySpending(workspaceId: Long, range: MonthRange): Flow<List<CategorySpending>> =
        movementDao.getCategorySpending(workspaceId, range.start, range.endExclusive)
    fun getMonthlyTotals(workspaceId: Long, range: MonthRange): Flow<List<MonthlyTotal>> =
        movementDao.getMonthlyTotals(workspaceId, range.start, range.endExclusive)
    fun getPlanPayments(workspaceId: Long): Flow<List<MovementEntity>> = movementDao.getPlanPayments(workspaceId)

    suspend fun getMovementById(movementId: Long): MovementEntity? = movementDao.getMovementByIdOnce(movementId)

    suspend fun insertMovement(movement: MovementEntity) {
        validate(movement)
        movementDao.insert(movement)
    }

    /** El saldo se deriva de los movimientos, así que basta con reemplazar la fila. */
    suspend fun updateMovement(movement: MovementEntity) {
        validate(movement)
        movementDao.update(movement)
    }

    private fun validate(movement: MovementEntity) {
        // Un ajuste lleva signo; el resto de movimientos siempre es positivo.
        if (movement.type == MovementType.AJUSTE) {
            require(movement.amountCents != 0L) { "El ajuste no puede ser cero" }
        } else {
            require(movement.amountCents > 0) { "El monto debe ser mayor que cero" }
        }
        if (movement.type == MovementType.TRANSFERENCIA) {
            require(movement.destinationAccountId != null && movement.destinationAccountId != movement.accountId) {
                "Una transferencia necesita una cuenta destino distinta a la de origen"
            }
        }
    }

    /**
     * Borra el movimiento y, si pagaba un vencimiento de un plan, lo deja pendiente otra vez: las
     * dos cosas o ninguna. También es lo que hace "Deshacer" tras pagar.
     */
    suspend fun deleteMovement(movementId: Long) = database.withTransaction {
        val movement = movementDao.getMovementByIdOnce(movementId) ?: return@withTransaction
        movementDao.delete(movement)
        val dueDate = movement.planDueDate ?: return@withTransaction
        val plan = movement.planId?.let { planDao.getPlanByIdOnce(it) } ?: return@withTransaction
        // Un plan activo nunca avanza al reabrir; uno terminado vuelve a la fecha liberada.
        val nextDueDate = if (plan.isActive) minOf(plan.nextDueDate, dueDate) else dueDate
        planDao.update(plan.copy(nextDueDate = nextDueDate, isActive = true))
    }
}
