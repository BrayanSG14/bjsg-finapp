package com.sowel.misfinanzas.ui.feature.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sowel.misfinanzas.data.local.entity.CategoryEntity
import com.sowel.misfinanzas.data.local.entity.CategoryType
import com.sowel.misfinanzas.data.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class CategoryViewModel(private val repository: CategoryRepository) : ViewModel() {
    fun categoriesForWorkspace(workspaceId: Long, type: CategoryType): Flow<List<CategoryEntity>> =
        repository.getCategoriesByType(workspaceId, type)

    fun allCategories(workspaceId: Long): Flow<List<CategoryEntity>> =
        repository.getAllCategories(workspaceId)

    fun categoryById(categoryId: Long): Flow<CategoryEntity?> =
        repository.getCategoryById(categoryId)

    /** [onDone] recibe el id de la categoría creada. */
    fun addCategory(category: CategoryEntity, onDone: (Long) -> Unit) {
        viewModelScope.launch {
            onDone(repository.insert(category))
        }
    }

    fun updateCategory(category: CategoryEntity, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.update(category)
            onDone()
        }
    }

    fun deleteCategory(category: CategoryEntity, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.delete(category)
            onDone()
        }
    }
}
