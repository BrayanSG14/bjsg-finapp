package com.sowel.misfinanzas.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import com.sowel.misfinanzas.data.local.entity.MovementEntity
import com.sowel.misfinanzas.data.local.entity.MovementType

data class CategorySpending(
    val categoryId: Long?,
    val total: Long
)

/** Total de ingresos o de gastos de un mes local, con formato `yyyy-MM`. */
data class MonthlyTotal(
    val yearMonth: String,
    val type: MovementType,
    val total: Long
)

@Dao
interface MovementDao {
    @Query("SELECT * FROM movements WHERE workspaceId = :workspaceId ORDER BY date DESC")
    fun getAllMovements(workspaceId: Long): Flow<List<MovementEntity>>

    @Query("SELECT * FROM movements WHERE accountId = :accountId OR destinationAccountId = :accountId ORDER BY date DESC")
    fun getMovementsByAccount(accountId: Long): Flow<List<MovementEntity>>

    @Query("""
        SELECT categoryId, SUM(amountCents) as total
        FROM movements
        WHERE workspaceId = :workspaceId AND type = 'GASTO' AND date >= :start AND date < :endExclusive
        GROUP BY categoryId
        ORDER BY total DESC
    """)
    fun getCategorySpending(workspaceId: Long, start: Long, endExclusive: Long): Flow<List<CategorySpending>>

    /** Solo devuelve los meses con movimientos; los vacíos los rellena `monthlySummaries`. */
    @Query("""
        SELECT strftime('%Y-%m', date/1000, 'unixepoch', 'localtime') AS yearMonth, type, SUM(amountCents) AS total
        FROM movements
        WHERE workspaceId = :workspaceId AND type IN ('INGRESO', 'GASTO')
            AND date >= :start AND date < :endExclusive
        GROUP BY yearMonth, type
    """)
    fun getMonthlyTotals(workspaceId: Long, start: Long, endExclusive: Long): Flow<List<MonthlyTotal>>

    @Query("SELECT * FROM movements WHERE workspaceId = :workspaceId AND planId IS NOT NULL")
    fun getPlanPayments(workspaceId: Long): Flow<List<MovementEntity>>

    @Query("SELECT * FROM movements WHERE id = :movementId")
    suspend fun getMovementByIdOnce(movementId: Long): MovementEntity?

    @Query("SELECT COUNT(*) FROM movements WHERE planId = :planId AND planDueDate = :planDueDate")
    suspend fun countPlanPayments(planId: Long, planDueDate: Long): Int

    @Query("SELECT * FROM movements")
    suspend fun getAllMovementsOnce(): List<MovementEntity>

    @Query("DELETE FROM movements")
    suspend fun deleteAll()

    @Insert
    suspend fun insert(movement: MovementEntity): Long

    @Update
    suspend fun update(movement: MovementEntity)

    @Delete
    suspend fun delete(movement: MovementEntity)
}