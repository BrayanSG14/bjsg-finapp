package com.sowel.misfinanzas.ui.feature.movements

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sowel.misfinanzas.R
import com.sowel.misfinanzas.core.AppViewModelProvider
import com.sowel.misfinanzas.data.local.entity.MovementEntity
import com.sowel.misfinanzas.data.local.entity.MovementType
import com.sowel.misfinanzas.ui.components.AddAction
import com.sowel.misfinanzas.ui.components.AppListScreen
import com.sowel.misfinanzas.ui.components.EmptyState
import com.sowel.misfinanzas.ui.feature.accounts.AccountViewModel
import com.sowel.misfinanzas.ui.feature.categories.CategoryViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

@Composable
fun MovimientosScreen(
    workspaceId: Long,
    onAddMovement: () -> Unit,
    onEditMovement: (Long) -> Unit,
    initialFilter: MovementFilter = MovementFilter()
) {
    val movementViewModel: MovementViewModel = viewModel(
        factory = AppViewModelProvider.Factory
    )
    val accountViewModel: AccountViewModel = viewModel(
        factory = AppViewModelProvider.Factory
    )
    val categoryViewModel: CategoryViewModel = viewModel(
        factory = AppViewModelProvider.Factory
    )

    // null mientras carga, para no enseñar un instante el estado vacío.
    val movements by remember(workspaceId) { movementViewModel.movementsForWorkspace(workspaceId) }
        .collectAsStateWithLifecycle(initialValue = null)
    // Las archivadas también, para nombrarlas en el historial.
    val accounts by remember(workspaceId) { accountViewModel.accountsIncludingArchived(workspaceId) }
        .collectAsStateWithLifecycle(initialValue = null)
    val categories by remember(workspaceId) { categoryViewModel.allCategories(workspaceId) }
        .collectAsStateWithLifecycle(initialValue = null)

    val accountNameById = remember(accounts) { accounts?.associate { it.id to it.name } }
    val categoryNameById = remember(categories) { categories?.associate { it.id to it.name } }

    // El filtro se guarda junto a su espacio: sus cuentas y categorías no existen en otro.
    var saved by rememberSaveable { mutableStateOf(workspaceId to initialFilter) }
    val filter = saved.second.takeIf { saved.first == workspaceId } ?: MovementFilter()

    val noCategory = stringResource(R.string.no_category)
    val days = remember(movements, filter, categoryNameById, accountNameById) {
        movements?.matching(filter, categoryNameById.orEmpty(), accountNameById.orEmpty(), noCategory)
            ?.groupByDay()
    }

    // Solo se ofrece lo que aparece en el historial, más lo que ya esté elegido.
    val months = remember(movements, filter.month) {
        val zone = ZoneId.systemDefault()
        (movements.orEmpty().map { YearMonth.from(Instant.ofEpochMilli(it.date).atZone(zone)) } +
                listOfNotNull(filter.month)).distinct().sortedDescending()
    }
    val accountOptions = remember(movements, accounts, filter.accountId) {
        val used = movements.orEmpty().flatMap { listOfNotNull(it.accountId, it.destinationAccountId) }
            .toSet() + listOfNotNull(filter.accountId)
        accounts.orEmpty().filter { it.id in used }.sortedBy { it.name }.map { it.id to it.name }
    }
    val uncategorized = stringResource(R.string.filter_no_category)
    val categoryOptions = remember(movements, categories, filter.categoryId) {
        val used = movements.orEmpty().mapNotNull { it.categoryId }.toSet() + listOfNotNull(filter.categoryId)
        val named = categories.orEmpty().filter { it.id in used }.sortedBy { it.name }.map { it.id to it.name }
        val hasUncategorized = filter.categoryId == NO_CATEGORY ||
                movements.orEmpty().any { it.type == MovementType.GASTO && it.categoryId == null }
        if (hasUncategorized) named + (NO_CATEGORY to uncategorized) else named
    }

    var openMovement by remember { mutableStateOf<MovementEntity?>(null) }

    AppListScreen(
        title = stringResource(R.string.nav_movements),
        addAction = AddAction(stringResource(R.string.movement_add), onAddMovement)
    ) {
        if (days == null || accountNameById == null || categoryNameById == null) return@AppListScreen
        if (movements.isNullOrEmpty() && !filter.isActive) {
            item(key = "empty") {
                EmptyState(stringResource(R.string.movements_empty))
            }
            return@AppListScreen
        }
        item(key = "filters") {
            MovementFilterBar(
                filter = filter,
                months = months,
                accounts = accountOptions,
                categories = categoryOptions,
                onChange = { saved = workspaceId to it }
            )
        }
        if (days.isEmpty()) {
            item(key = "noMatches") {
                EmptyState(stringResource(R.string.movements_no_matches))
            }
        }
        movementLedger(
            days = days,
            today = LocalDate.now(),
            categoryNames = categoryNameById,
            accountNames = accountNameById,
            effectOf = { it.effectOnWorkspace() },
            onMovementClick = { openMovement = it }
        )
    }

    openMovement?.let { movement ->
        MovementSheet(
            movement = movement,
            categoryNames = categoryNameById.orEmpty(),
            accountNames = accountNameById.orEmpty(),
            effectCents = movement.effectOnWorkspace(),
            onEdit = {
                openMovement = null
                onEditMovement(movement.id)
            },
            onDelete = { movementViewModel.deleteMovement(movement) { openMovement = null } },
            onDismiss = { openMovement = null }
        )
    }
}

private fun MovementEntity.effectOnWorkspace(): Long? = when (type) {
    MovementType.INGRESO, MovementType.AJUSTE -> amountCents
    MovementType.GASTO -> -amountCents
    // Cambia de cuenta, pero el total del espacio es el mismo.
    MovementType.TRANSFERENCIA -> null
}
