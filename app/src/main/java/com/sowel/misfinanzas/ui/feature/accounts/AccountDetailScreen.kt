package com.sowel.misfinanzas.ui.feature.accounts

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sowel.misfinanzas.R
import com.sowel.misfinanzas.core.AppViewModelProvider
import com.sowel.misfinanzas.core.money.formatCents
import com.sowel.misfinanzas.data.local.entity.AccountType
import com.sowel.misfinanzas.data.local.entity.AccountWithBalance
import com.sowel.misfinanzas.data.local.entity.MovementEntity
import com.sowel.misfinanzas.data.local.entity.effectOn
import com.sowel.misfinanzas.domain.calculateBalanceHistory
import com.sowel.misfinanzas.domain.monthlyYieldCents
import com.sowel.misfinanzas.ui.components.AddAction
import com.sowel.misfinanzas.ui.components.AppListScreen
import com.sowel.misfinanzas.ui.components.EmptyState
import com.sowel.misfinanzas.ui.components.MoneyText
import com.sowel.misfinanzas.ui.components.PrimaryButton
import com.sowel.misfinanzas.ui.components.QuietButton
import com.sowel.misfinanzas.ui.components.SectionHeader
import com.sowel.misfinanzas.ui.components.charts.SimpleLineChart
import com.sowel.misfinanzas.ui.feature.categories.CategoryViewModel
import com.sowel.misfinanzas.ui.feature.movements.MovementSheet
import com.sowel.misfinanzas.ui.feature.movements.MovementViewModel
import com.sowel.misfinanzas.ui.feature.movements.groupByDay
import com.sowel.misfinanzas.ui.feature.movements.movementLedger
import com.sowel.misfinanzas.ui.util.availabilityLabel
import com.sowel.misfinanzas.ui.util.formatDateShort
import com.sowel.misfinanzas.ui.util.label
import com.sowel.misfinanzas.ui.util.yieldLabel
import java.time.LocalDate
import kotlin.math.abs

@Composable
fun AccountDetailScreen(
    workspaceId: Long,
    accountId: Long,
    onEdit: () -> Unit,
    onEditMovement: (Long) -> Unit,
    onAddMovement: () -> Unit
) {
    val accountViewModel: AccountViewModel = viewModel(
        factory = AppViewModelProvider.Factory
    )
    val movementViewModel: MovementViewModel = viewModel(
        factory = AppViewModelProvider.Factory
    )
    val categoryViewModel: CategoryViewModel = viewModel(
        factory = AppViewModelProvider.Factory
    )

    val account by remember(accountId) { accountViewModel.accountById(accountId) }
        .collectAsStateWithLifecycle(initialValue = null)
    // null mientras carga, para no enseñar un instante el estado vacío.
    val movements by remember(accountId) { movementViewModel.movementsForAccount(accountId) }
        .collectAsStateWithLifecycle(initialValue = null)
    val allAccounts by remember(workspaceId) { accountViewModel.accountsIncludingArchived(workspaceId) }
        .collectAsStateWithLifecycle(initialValue = null)
    val categories by remember(workspaceId) { categoryViewModel.allCategories(workspaceId) }
        .collectAsStateWithLifecycle(initialValue = null)

    val balanceHistory = remember(movements, account) {
        account?.let { calculateBalanceHistory(movements.orEmpty(), accountId, it.balanceCents) }.orEmpty()
    }
    val days = remember(movements) { movements?.groupByDay() }
    val accountNameById = remember(allAccounts) { allAccounts?.associate { it.id to it.name } }
    val categoryNameById = remember(categories) { categories?.associate { it.id to it.name } }

    var openMovement by remember { mutableStateOf<MovementEntity?>(null) }
    var payingCard by rememberSaveable { mutableStateOf(false) }

    AppListScreen(
        title = null,
        addAction = AddAction(stringResource(R.string.movement_add), onAddMovement)
    ) {
        account?.let { item(key = "account") { AccountHeader(it, onEdit, onPayCard = { payingCard = true }) } }
        if (days == null || accountNameById == null || categoryNameById == null) return@AppListScreen

        if (balanceHistory.size >= 2) {
            item(key = "history") {
                SectionHeader(stringResource(R.string.account_balance_history))
                SimpleLineChart(
                    pointsCents = balanceHistory,
                    startLabel = movements?.lastOrNull()?.let { formatDateShort(it.date) }.orEmpty(),
                    endLabel = stringResource(R.string.date_today),
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(152.dp)
                )
            }
        }

        item(key = "title") { SectionHeader(stringResource(R.string.account_ledger)) }
        if (days.isEmpty()) {
            item(key = "empty") { EmptyState(stringResource(R.string.account_ledger_empty)) }
        }
        movementLedger(
            days = days,
            today = LocalDate.now(),
            categoryNames = categoryNameById,
            accountNames = accountNameById,
            effectOf = { it.effectOn(accountId) },
            onMovementClick = { openMovement = it },
            insideAccount = true
        )
    }

    val card = account
    val sources = allAccounts
    if (payingCard && card != null && sources != null) {
        PayCardSheet(
            card = card,
            sources = sources.filter { !it.isArchived && !it.type.isDebt }.sortedBy { it.name },
            onPay = { movementViewModel.addMovement(it) {} },
            onDismiss = { payingCard = false }
        )
    }

    openMovement?.let { movement ->
        MovementSheet(
            movement = movement,
            categoryNames = categoryNameById.orEmpty(),
            accountNames = accountNameById.orEmpty(),
            effectCents = movement.effectOn(accountId),
            onEdit = {
                openMovement = null
                onEditMovement(movement.id)
            },
            onDelete = { movementViewModel.deleteMovement(movement) { openMovement = null } },
            onDismiss = { openMovement = null }
        )
    }
}

/** Nombre, tipo y saldo, directos sobre la página. En las deudas el rótulo dice si se debe o sobra. */
@Composable
private fun AccountHeader(account: AccountWithBalance, onEdit: () -> Unit, onPayCard: () -> Unit) {
    val balance = account.balanceCents
    val isDebt = account.type.isDebt
    val balanceLabel = when {
        !isDebt -> R.string.account_balance
        balance < 0 -> R.string.account_debt
        balance > 0 -> R.string.account_in_favor
        else -> R.string.account_no_debt
    }

    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = account.name,
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.weight(1f).semantics { heading() }
            )
            QuietButton(stringResource(R.string.account_edit), onEdit, flushEnd = true)
        }
        Text(
            text = listOfNotNull(account.type.label(), account.yieldLabel(), account.availabilityLabel())
                .joinToString(" · "),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = stringResource(balanceLabel),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 28.dp)
        )
        MoneyText(formatCents(if (isDebt) abs(balance) else balance))
        monthlyYieldCents(account)?.let { monthly ->
            Text(
                text = stringResource(R.string.account_monthly_yield, formatCents(monthly)),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (account.type == AccountType.TARJETA_CREDITO && balance < 0) {
            PrimaryButton(
                text = stringResource(R.string.card_pay),
                onClick = onPayCard,
                modifier = Modifier.fillMaxWidth().padding(top = 20.dp)
            )
        }
    }
}
