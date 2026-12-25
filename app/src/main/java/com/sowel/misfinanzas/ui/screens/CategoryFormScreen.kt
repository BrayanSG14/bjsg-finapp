package com.sowel.misfinanzas.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sowel.misfinanzas.MisFinanzasApplication
import com.sowel.misfinanzas.data.local.CategoryEntity
import com.sowel.misfinanzas.data.local.CategoryType
import com.sowel.misfinanzas.ui.viewmodel.CategoryViewModel
import com.sowel.misfinanzas.ui.viewmodel.CategoryViewModelFactory

@Composable
fun CategoryFormScreen(workspaceId: Long, categoryId: Long?, onDone: () -> Unit) {
    val context = LocalContext.current
    val app = context.applicationContext as MisFinanzasApplication
    val categoryViewModel: CategoryViewModel = viewModel(
        factory = CategoryViewModelFactory(app.container.categoryRepository)
    )

    val existingCategory by if (categoryId != null) {
        remember(categoryId) { categoryViewModel.categoryById(categoryId) }.collectAsStateWithLifecycle(initialValue = null)
    } else {
        remember { mutableStateOf<CategoryEntity?>(null) }
    }

    var name by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(CategoryType.GASTO) }
    var loadedExisting by remember { mutableStateOf(false) }

    LaunchedEffect(existingCategory) {
        val category = existingCategory
        if (category != null && !loadedExisting) {
            name = category.name
            selectedType = category.type
            loadedExisting = true
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = if (categoryId == null) "Nueva categoría" else "Editar categoría",
            style = MaterialTheme.typography.headlineMedium
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nombre") },
            modifier = Modifier.fillMaxWidth()
        )

        Text(text = "Tipo", style = MaterialTheme.typography.bodyMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = selectedType == CategoryType.GASTO,
                onClick = { selectedType = CategoryType.GASTO },
                label = { Text("Gasto") }
            )
            FilterChip(
                selected = selectedType == CategoryType.INGRESO,
                onClick = { selectedType = CategoryType.INGRESO },
                label = { Text("Ingreso") }
            )
        }

        Button(
            onClick = {
                val colorHex = if (selectedType == CategoryType.GASTO) "#FF6B6B" else "#00D9A3"
                val existing = existingCategory
                if (existing != null) {
                    categoryViewModel.updateCategory(
                        existing.copy(name = name.ifBlank { "Sin nombre" }, type = selectedType, colorHex = colorHex),
                        onDone = onDone
                    )
                } else {
                    categoryViewModel.addCategory(
                        CategoryEntity(
                            workspaceId = workspaceId,
                            name = name.ifBlank { "Sin nombre" },
                            icon = "category",
                            colorHex = colorHex,
                            type = selectedType
                        ),
                        onDone = onDone
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (categoryId == null) "Guardar categoría" else "Guardar cambios")
        }

        if (existingCategory != null) {
            OutlinedButton(
                onClick = { existingCategory?.let { categoryViewModel.deleteCategory(it, onDone) } },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Eliminar categoría")
            }
        }
    }
}