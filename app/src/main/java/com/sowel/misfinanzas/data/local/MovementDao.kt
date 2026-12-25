package com.sowel.misfinanzas.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

data class CategorySpending(
    val categoryId: Long?,
    val total: Long
)

data class MonthlySpending(
    val yearMonth: String,
    val total: Long
)

@Dao
interface MovementDao {
    @Query("SELECT * FROM movements WHERE workspaceId = :workspaceId ORDER BY date DESC")
    fun getAllMovements(workspaceId: Long): Flow<List<MovementEntity>>

    @Query("SELECT * FROM movements WHERE accountId = :accountId OR destinationAccountId = :accountId ORDER BY date DESC")
    fun getMovementsByAccount(accountId: Long): Flow<List<MovementEntity>>

    @Query("SELECT * FROM movements WHERE workspaceId = :workspaceId AND date BETWEEN :start AND :end ORDER BY date DESC")
    fun getMovementsByDateRange(workspaceId: Long, start: Long, end: Long): Flow<List<MovementEntity>>

    @Query("""
        SELECT categoryId, SUM(amountCents) as total
        FROM movements
        WHERE workspaceId = :workspaceId AND type = 'GASTO' AND date BETWEEN :start AND :end
        GROUP BY categoryId
        ORDER BY total DESC
    """)
    fun getCategorySpending(workspaceId: Long, start: Long, end: Long): Flow<List<CategorySpending>>

    @Query("SELECT SUM(amountCents) FROM movements WHERE workspaceId = :workspaceId AND type = :type AND date BETWEEN :start AND :end")
    fun getTotalByType(workspaceId: Long, type: MovementType, start: Long, end: Long): Flow<Long?>

    @Query("""
        SELECT strftime('%Y-%m', date/1000, 'unixepoch') as yearMonth, SUM(amountCents) as total
        FROM movements
        WHERE workspaceId = :workspaceId AND type = 'GASTO'
        GROUP BY yearMonth
        ORDER BY yearMonth DESC
        LIMIT :months
    """)
    fun getMonthlySpending(workspaceId: Long, months: Int): Flow<List<MonthlySpending>>

    @Query("SELECT * FROM movements")
    suspend fun getAllMovementsOnce(): List<MovementEntity>

    @Insert
    suspend fun insert(movement: MovementEntity): Long

    @Update
    suspend fun update(movement: MovementEntity)

    @Delete
    suspend fun delete(movement: MovementEntity)
}