package com.sowel.misfinanzas.ui.feature.categories

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sowel.misfinanzas.R
import com.sowel.misfinanzas.core.AppViewModelProvider
import com.sowel.misfinanzas.data.local.entity.CategoryEntity
import com.sowel.misfinanzas.data.local.entity.CategoryType
import com.sowel.misfinanzas.ui.components.AppScrollScreen
import com.sowel.misfinanzas.ui.components.AppTextField
import com.sowel.misfinanzas.ui.components.PrimaryButton
import com.sowel.misfinanzas.ui.components.QuietButton
import com.sowel.misfinanzas.ui.components.glass.ConfirmSheet
import com.sowel.misfinanzas.ui.components.glass.GlassSegmentedControl
import com.sowel.misfinanzas.ui.theme.Spacing
import com.sowel.misfinanzas.ui.util.defaultColorHex
import com.sowel.misfinanzas.ui.util.label

@Composable
fun CategoryFormScreen(workspaceId: Long, categoryId: Long?, onDone: () -> Unit) {
    val categoryViewModel: CategoryViewModel = viewModel(
        factory = AppViewModelProvider.Factory
    )

    val existingCategory by if (categoryId != null) {
        remember(categoryId) { categoryViewModel.categoryById(categoryId) }.collectAsStateWithLifecycle(initialValue = null)
    } else {
        remember { mutableStateOf<CategoryEntity?>(null) }
    }

    var name by rememberSaveable { mutableStateOf("") }
    var selectedType by rememberSaveable { mutableStateOf(CategoryType.GASTO) }
    var loadedExisting by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(existingCategory) {
        val category = existingCategory
        if (category != null && !loadedExisting) {
            name = category.name
            selectedType = category.type
            loadedExisting = true
        }
    }

    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    var showNameError by rememberSaveable { mutableStateOf(false) }
    val nameFocus = remember { FocusRequester() }

    AppScrollScreen(
        title = stringResource(if (categoryId == null) R.string.category_new else R.string.category_edit),
        itemSpacing = Spacing.field
    ) {
        AppTextField(
            value = name,
            onValueChange = { name = it },
            label = stringResource(R.string.field_name),
            singleLine = true,
            errorText = stringResource(R.string.name_required).takeIf { showNameError && name.isBlank() },
            modifier = Modifier.focusRequester(nameFocus)
        )

        GlassSegmentedControl(
            options = listOf(CategoryType.GASTO, CategoryType.INGRESO),
            selectedKey = selectedType,
            keyOf = { it },
            label = { it.label() },
            onSelect = { selectedType = it },
            modifier = Modifier.fillMaxWidth()
        )

        PrimaryButton(
            text = stringResource(if (categoryId == null) R.string.category_save else R.string.action_save_changes),
            onClick = {
                if (name.isBlank()) {
                    showNameError = true
                    nameFocus.requestFocus()
                    return@PrimaryButton
                }
                val colorHex = selectedType.defaultColorHex()
                val existing = existingCategory
                if (existing != null) {
                    categoryViewModel.updateCategory(
                        existing.copy(
                            name = name.trim(),
                            type = selectedType,
                            // El color guardado solo se reemplaza si cambia el tipo.
                            colorHex = if (selectedType == existing.type) existing.colorHex else colorHex
                        ),
                        onDone = onDone
                    )
                } else {
                    categoryViewModel.addCategory(
                        CategoryEntity(
                            workspaceId = workspaceId,
                            name = name.trim(),
                            icon = "category",
                            colorHex = colorHex,
                            type = selectedType
                        ),
                        onDone = { onDone() }
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        if (existingCategory != null) {
            QuietButton(
                text = stringResource(R.string.category_delete),
                onClick = { confirmDelete = true },
                destructive = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    val categoryToDelete = existingCategory
    if (confirmDelete && categoryToDelete != null) {
        ConfirmSheet(
            title = stringResource(R.string.category_delete_title, categoryToDelete.name),
            text = stringResource(R.string.category_delete_body),
            confirmLabel = stringResource(R.string.action_delete),
            onConfirm = { categoryViewModel.deleteCategory(categoryToDelete, onDone) },
            onDismiss = { confirmDelete = false }
        )
    }
}
