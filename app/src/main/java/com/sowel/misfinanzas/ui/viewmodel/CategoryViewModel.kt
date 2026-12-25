package com.sowel.misfinanzas.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sowel.misfinanzas.data.local.CategoryEntity
import com.sowel.misfinanzas.data.local.CategoryType
import com.sowel.misfinanzas.data.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class CategoryViewModel(private val repository: CategoryRepository) : ViewModel() {
    fun categoriesForWorkspace(workspaceId: Long, type: CategoryType): Flow<List<CategoryEntity>> =
        repository.getCategoriesByType(workspaceId, type)

    fun categoryById(categoryId: Long): Flow<CategoryEntity?> =
        repository.getCategoryById(categoryId)

    fun addCategory(category: CategoryEntity, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.insert(category)
            onDone()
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

class CategoryViewModelFactory(private val repository: CategoryRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return CategoryViewModel(repository) as T
    }
}