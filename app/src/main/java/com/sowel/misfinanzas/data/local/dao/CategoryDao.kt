package com.sowel.misfinanzas.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import com.sowel.misfinanzas.data.local.entity.CategoryEntity
import com.sowel.misfinanzas.data.local.entity.CategoryType

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories WHERE workspaceId = :workspaceId ORDER BY name ASC")
    fun getAllCategories(workspaceId: Long): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE workspaceId = :workspaceId AND type = :type ORDER BY name ASC")
    fun getCategoriesByType(workspaceId: Long, type: CategoryType): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE id = :categoryId")
    fun getCategoryById(categoryId: Long): Flow<CategoryEntity?>

    @Query("SELECT * FROM categories")
    suspend fun getAllCategoriesOnce(): List<CategoryEntity>

    @Query("DELETE FROM categories")
    suspend fun deleteAll()

    @Insert
    suspend fun insert(category: CategoryEntity): Long

    @Update
    suspend fun update(category: CategoryEntity)

    @Delete
    suspend fun delete(category: CategoryEntity)
}