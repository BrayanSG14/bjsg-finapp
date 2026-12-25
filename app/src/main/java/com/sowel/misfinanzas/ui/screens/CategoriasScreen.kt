package com.sowel.misfinanzas.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sowel.misfinanzas.MisFinanzasApplication
import com.sowel.misfinanzas.data.local.CategoryType
import com.sowel.misfinanzas.ui.components.GlassCard
import com.sowel.misfinanzas.ui.viewmodel.CategoryViewModel
import com.sowel.misfinanzas.ui.viewmodel.CategoryViewModelFactory
import dev.chrisbanes.haze.HazeState

@Composable
fun CategoriasScreen(
    workspaceId: Long,
    hazeState: HazeState,
    onAddCategory: () -> Unit,
    onCategoryClick: (Long) -> Unit
) {
    val context = LocalContext.current
    val app = context.applicationContext as MisFinanzasApplication
    val categoryViewModel: CategoryViewModel = viewModel(
        factory = CategoryViewModelFactory(app.container.categoryRepository)
    )

    val gastoCategories by remember(workspaceId) { categoryViewModel.categoriesForWorkspace(workspaceId, CategoryType.GASTO) }
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val ingresoCategories by remember(workspaceId) { categoryViewModel.categoriesForWorkspace(workspaceId, CategoryType.INGRESO) }
        .collectAsStateWithLifecycle(initialValue = emptyList())

    val secondaryTextColor = MaterialTheme.colorScheme.onSurfaceVariant

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(text = "Categorías", style = MaterialTheme.typography.headlineMedium)

            Text(text = "Gastos", style = MaterialTheme.typography.titleMedium)
            GlassCard(hazeState = hazeState, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    gastoCategories.forEach { category ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onCategoryClick(category.id) }
                                .padding(horizontal = 20.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = category.name, style = MaterialTheme.typography.bodyLarge)
                            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = secondaryTextColor)
                        }
                    }
                }
            }

            Text(text = "Ingresos", style = MaterialTheme.typography.titleMedium)
            GlassCard(hazeState = hazeState, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    ingresoCategories.forEach { category ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onCategoryClick(category.id) }
                                .padding(horizontal = 20.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = category.name, style = MaterialTheme.typography.bodyLarge)
                            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = secondaryTextColor)
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onAddCategory,
            modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp)
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Agregar categoría")
        }
    }
}