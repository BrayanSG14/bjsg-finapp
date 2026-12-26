package com.sowel.misfinanzas.ui.feature.categories

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sowel.misfinanzas.R
import com.sowel.misfinanzas.core.AppViewModelProvider
import com.sowel.misfinanzas.data.local.entity.CategoryEntity
import com.sowel.misfinanzas.data.local.entity.CategoryType
import com.sowel.misfinanzas.ui.components.AddAction
import com.sowel.misfinanzas.ui.components.AppRow
import com.sowel.misfinanzas.ui.components.AppScrollScreen
import com.sowel.misfinanzas.ui.components.EntityIcon
import com.sowel.misfinanzas.ui.components.RowChevron
import com.sowel.misfinanzas.ui.components.RowDivider
import com.sowel.misfinanzas.ui.components.SectionHeader

@Composable
fun CategoriasScreen(
    workspaceId: Long,
    onAddCategory: () -> Unit,
    onCategoryClick: (Long) -> Unit
) {
    val categoryViewModel: CategoryViewModel = viewModel(
        factory = AppViewModelProvider.Factory
    )

    val gastoCategories by remember(workspaceId) { categoryViewModel.categoriesForWorkspace(workspaceId, CategoryType.GASTO) }
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val ingresoCategories by remember(workspaceId) { categoryViewModel.categoriesForWorkspace(workspaceId, CategoryType.INGRESO) }
        .collectAsStateWithLifecycle(initialValue = emptyList())

    AppScrollScreen(
        title = stringResource(R.string.categories_title),
        addAction = AddAction(stringResource(R.string.category_add), onAddCategory)
    ) {
        CategorySection(stringResource(R.string.expenses), gastoCategories, onCategoryClick, first = true)
        CategorySection(stringResource(R.string.income), ingresoCategories, onCategoryClick)
    }
}

@Composable
private fun CategorySection(title: String, categories: List<CategoryEntity>, onClick: (Long) -> Unit, first: Boolean = false) {
    SectionHeader(title, first = first)
    categories.forEachIndexed { index, category ->
        if (index > 0) RowDivider()
        AppRow(
            title = category.name,
            leading = { EntityIcon(category.icon) },
            onClick = { onClick(category.id) }
        ) { RowChevron() }
    }
}
