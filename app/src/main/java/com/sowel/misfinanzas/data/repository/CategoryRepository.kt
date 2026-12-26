package com.sowel.misfinanzas.data.repository

import com.sowel.misfinanzas.data.local.dao.CategoryDao
import com.sowel.misfinanzas.data.local.entity.CategoryEntity
import com.sowel.misfinanzas.data.local.entity.CategoryType
import kotlinx.coroutines.flow.Flow

class CategoryRepository(private val dao: CategoryDao) {
    fun getAllCategories(workspaceId: Long): Flow<List<CategoryEntity>> = dao.getAllCategories(workspaceId)
    fun getCategoriesByType(workspaceId: Long, type: CategoryType): Flow<List<CategoryEntity>> = dao.getCategoriesByType(workspaceId, type)
    fun getCategoryById(categoryId: Long): Flow<CategoryEntity?> = dao.getCategoryById(categoryId)
    suspend fun insert(category: CategoryEntity): Long = dao.insert(category)
    suspend fun update(category: CategoryEntity) = dao.update(category)
    suspend fun delete(category: CategoryEntity) = dao.delete(category)
}