package com.sowel.misfinanzas.ui.feature.movements

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sowel.misfinanzas.R
import com.sowel.misfinanzas.core.AppViewModelProvider
import com.sowel.misfinanzas.data.local.entity.CategoryType
import com.sowel.misfinanzas.data.local.entity.MovementType
import com.sowel.misfinanzas.ui.components.AppScrollScreen
import com.sowel.misfinanzas.ui.components.ChipAction
import com.sowel.misfinanzas.ui.components.ChipGroup
import com.sowel.misfinanzas.ui.components.AppTextField
import com.sowel.misfinanzas.ui.components.ChoiceField
import com.sowel.misfinanzas.ui.components.MoneyField
import com.sowel.misfinanzas.ui.components.PrimaryButton
import com.sowel.misfinanzas.ui.components.RowDivider
import com.sowel.misfinanzas.ui.components.glass.GlassSegmentedControl
import com.sowel.misfinanzas.ui.feature.accounts.AccountViewModel
import com.sowel.misfinanzas.ui.feature.categories.CategoryViewModel
import com.sowel.misfinanzas.ui.feature.categories.NewCategorySheet
import com.sowel.misfinanzas.ui.theme.Spacing
import com.sowel.misfinanzas.ui.util.label
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Alta ([movementId] null) y edición de un movimiento. Los ajustes de saldo no se editan aquí.
 *
 * @param initialAccountId cuenta ya elegida al dar de alta desde su detalle.
 */
@Composable
fun AddMovementScreen(
    workspaceId: Long,
    movementId: Long?,
    onDone: () -> Unit,
    initialAccountId: Long? = null
) {
    val movementViewModel: MovementViewModel = viewModel(factory = AppViewModelProvider.Factory)
    val accountViewModel: AccountViewModel = viewModel(factory = AppViewModelProvider.Factory)
    val categoryViewModel: CategoryViewModel = viewModel(factory = AppViewModelProvider.Factory)

    LaunchedEffect(movementId) { movementViewModel.openForm(movementId, initialAccountId) }
    LaunchedEffect(movementViewModel.isFormDone) {
        if (movementViewModel.isFormDone) onDone()
    }

    val draft = movementViewModel.draft ?: return
    val original = movementViewModel.original
    val update = movementViewModel::updateDraft

    // null mientras carga, para no decir un instante que faltan cuentas.
    val loadedAccounts by remember(workspaceId) { accountViewModel.accountsIncludingArchived(workspaceId) }
        .collectAsStateWithLifecycle(initialValue = null)
    // Las archivadas solo se ofrecen si el movimiento que se edita ya las usaba.
    val accounts = loadedAccounts.orEmpty()
        .filter { !it.isArchived || it.id == original?.accountId || it.id == original?.destinationAccountId }
        .sortedBy { it.name }

    // De aquí salen la cuenta que se propone y el orden de las categorías.
    val loadedMovements by remember(workspaceId) { movementViewModel.movementsForWorkspace(workspaceId) }
        .collectAsStateWithLifecycle(initialValue = null)

    val suggestedAccountId = loadedMovements?.let { movements ->
        defaultAccountId(movements, accounts.map { it.id })
    }
    LaunchedEffect(suggestedAccountId, draft.accountId) {
        if (movementId == null && draft.accountId == null && suggestedAccountId != null) {
            update(draft.withAccount(suggestedAccountId))
        }
    }

    var creatingCategory by rememberSaveable { mutableStateOf(false) }

    val categoryType = if (draft.type == MovementType.INGRESO) CategoryType.INGRESO else CategoryType.GASTO
    val loadedCategories by remember(workspaceId, categoryType) {
        categoryViewModel.categoriesForWorkspace(workspaceId, categoryType)
    }.collectAsStateWithLifecycle(initialValue = null)
    // Se ordenan al llegar ambos, para que los chips no cambien de sitio a la vista.
    val categories = remember(loadedCategories, loadedMovements) {
        loadedMovements?.let { loadedCategories.orEmpty().sortedByUse(it) }.orEmpty()
    }

    val isTransfer = draft.type == MovementType.TRANSFERENCIA
    val canSave = !movementViewModel.isSaving &&
            (movementId == null || original != null) &&
            draft.isValid(accounts.map { it.id }.toSet(), categories.map { it.id }.toSet())

    AppScrollScreen(
        title = stringResource(if (movementId == null) R.string.movement_new else R.string.movement_edit),
        itemSpacing = Spacing.field,
        bottomBar = {
            PrimaryButton(
                text = stringResource(if (movementId == null) R.string.movement_save else R.string.action_save_changes),
                onClick = { movementViewModel.saveDraft(workspaceId, movementId) },
                enabled = canSave,
                modifier = Modifier.fillMaxWidth()
            )
        }
    ) {
        MoneyField(
            value = draft.amountText,
            onValueChange = { update(draft.copy(amountText = it)) },
            label = stringResource(R.string.field_amount),
            sign = when (draft.type) {
                MovementType.INGRESO -> "+"
                MovementType.GASTO -> "−"
                MovementType.TRANSFERENCIA, MovementType.AJUSTE -> ""
            },
            autoFocus = movementId == null
        )

        GlassSegmentedControl(
            options = listOf(MovementType.GASTO, MovementType.INGRESO, MovementType.TRANSFERENCIA),
            selectedKey = draft.type,
            keyOf = { it },
            label = { it.label() },
            onSelect = { update(draft.withType(it)) },
            modifier = Modifier.fillMaxWidth()
        )

        ChoiceField(
            label = stringResource(if (isTransfer) R.string.movement_field_source else R.string.field_account),
            options = accounts,
            isSelected = { it.id == draft.accountId },
            optionLabel = { it.name },
            onSelect = { update(draft.withAccount(it.id)) },
            emptyText = stringResource(R.string.accounts_missing).takeIf { loadedAccounts != null }
        )

        if (isTransfer) {
            ChoiceField(
                label = stringResource(R.string.movement_field_destination),
                options = accounts.filter { it.id != draft.accountId },
                isSelected = { it.id == draft.destinationAccountId },
                optionLabel = { it.name },
                onSelect = { update(draft.copy(destinationAccountId = it.id)) },
                emptyText = stringResource(R.string.movement_destination_missing).takeIf { loadedAccounts != null }
            )
        } else {
            ChoiceField(
                label = stringResource(R.string.field_category),
                options = categories,
                isSelected = { it.id == draft.categoryId },
                optionLabel = { it.name },
                onSelect = { update(draft.copy(categoryId = it.id)) },
                emptyText = stringResource(R.string.movement_categories_missing).takeIf { loadedCategories != null && loadedMovements != null },
                action = ChipAction(stringResource(R.string.movement_category_new)) { creatingCategory = true }
            )
        }

        Column {
            RowDivider()
            DateField(date = draft.date, onDateChange = { update(draft.copy(date = it)) })
            val today = LocalDate.now()
            val selectedDay = Instant.ofEpochMilli(draft.date).atZone(ZoneId.systemDefault()).toLocalDate()
            ChipGroup(
                options = listOf(today, today.minusDays(1)),
                isSelected = { it == selectedDay },
                label = { stringResource(if (it == today) R.string.date_today else R.string.date_yesterday) },
                onSelect = { update(draft.copy(date = withDay(draft.date, it))) },
                modifier = Modifier.padding(bottom = 8.dp)
            )
            RowDivider()
        }

        AppTextField(
            value = draft.note,
            onValueChange = { update(draft.copy(note = it)) },
            label = stringResource(R.string.movement_field_note),
            placeholder = stringResource(R.string.movement_field_note_example)
        )
    }

    if (creatingCategory) {
        NewCategorySheet(
            workspaceId = workspaceId,
            type = categoryType,
            onSave = { category ->
                categoryViewModel.addCategory(category) { id ->
                    // Se parte del borrador de ese momento, no del que había al abrir la hoja.
                    movementViewModel.draft?.let { update(it.copy(categoryId = id)) }
                }
            },
            onDismiss = { creatingCategory = false }
        )
    }
}
