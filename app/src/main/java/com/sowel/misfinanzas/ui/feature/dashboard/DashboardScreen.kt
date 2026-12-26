package com.sowel.misfinanzas.ui.feature.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sowel.misfinanzas.R
import com.sowel.misfinanzas.core.AppViewModelProvider
import com.sowel.misfinanzas.core.money.formatCents
import com.sowel.misfinanzas.data.local.entity.AccountWithBalance
import com.sowel.misfinanzas.data.local.entity.PlanType
import com.sowel.misfinanzas.domain.AvailableMoney
import com.sowel.misfinanzas.domain.MonthlySummary
import com.sowel.misfinanzas.domain.PendingPayment
import com.sowel.misfinanzas.ui.components.AccountDot
import com.sowel.misfinanzas.ui.components.AddAction
import com.sowel.misfinanzas.ui.components.AnimatedMoneyText
import com.sowel.misfinanzas.ui.components.AppListScreen
import com.sowel.misfinanzas.ui.components.AppRow
import com.sowel.misfinanzas.ui.components.EmptyState
import com.sowel.misfinanzas.ui.components.MoneyText
import com.sowel.misfinanzas.ui.components.PayMark
import com.sowel.misfinanzas.ui.components.PrimaryButton
import com.sowel.misfinanzas.ui.components.RowDivider
import com.sowel.misfinanzas.ui.components.SectionHeader
import com.sowel.misfinanzas.ui.feature.plans.PayPlanSheet
import com.sowel.misfinanzas.ui.feature.plans.PlanItem
import com.sowel.misfinanzas.ui.feature.plans.PlansViewModel
import com.sowel.misfinanzas.ui.feature.plans.payDescription
import com.sowel.misfinanzas.ui.theme.Radius
import com.sowel.misfinanzas.ui.theme.finance
import com.sowel.misfinanzas.ui.theme.pressable
import com.sowel.misfinanzas.ui.util.dueLabel
import com.sowel.misfinanzas.ui.util.formatAccountBalance
import com.sowel.misfinanzas.ui.util.formatSignedCents
import com.sowel.misfinanzas.ui.util.longLabel
import java.time.LocalDate

/** Las cuentas que caben sin convertir Inicio en otra lista; el resto está en su pestaña. */
private const val ACCOUNTS_SHOWN = 4

@Composable
fun DashboardScreen(
    workspaceId: Long,
    onAddMovement: () -> Unit = {},
    onSeeAccounts: () -> Unit = {},
    onSeeAnalysis: () -> Unit = {},
    onSeePlans: () -> Unit = {},
    onEditPlan: (Long) -> Unit = {},
    onAddAccount: () -> Unit = {},
    onAccountClick: (Long) -> Unit = {}
) {
    val viewModel: DashboardViewModel = viewModel(factory = AppViewModelProvider.Factory)
    LifecycleResumeEffect(workspaceId) {
        viewModel.load(workspaceId)
        onPauseOrDispose {}
    }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    // Mientras carga, o justo al cambiar de espacio, no se muestran cifras ajenas ni el estado vacío.
    val state = uiState?.takeIf { it.workspaceId == workspaceId }

    // Pagar desde aquí es exactamente lo mismo que pagar desde Pagos.
    val plansViewModel: PlansViewModel = viewModel(factory = AppViewModelProvider.Factory)
    LaunchedEffect(workspaceId) { plansViewModel.load(workspaceId) }
    val plansState by plansViewModel.uiState.collectAsStateWithLifecycle()
    var planPendingPayment by remember { mutableStateOf<PlanItem?>(null) }

    AppListScreen(title = null, addAction = AddAction(stringResource(R.string.movement_new), onAddMovement)) {
        if (state == null) return@AppListScreen

        if (state.accounts.isEmpty()) {
            item(key = "empty") {
                Text(
                    text = stringResource(R.string.home_empty_title),
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(top = 20.dp)
                )
                EmptyState(stringResource(R.string.home_empty_body)) {
                    PrimaryButton(stringResource(R.string.account_add), onAddAccount)
                }
            }
            return@AppListScreen
        }

        item(key = "available") { AvailableHero(state.available) }
        item(key = "month") { MonthPulse(state.month, onSeeAnalysis) }
        item(key = "upcoming") {
            UpcomingSection(
                upcoming = state.upcoming,
                today = state.today,
                onSeePlans = onSeePlans,
                onPay = { planId -> planPendingPayment = plansState.find(planId) }
            )
        }
        item(key = "accounts") { AccountsSection(state.accounts, onSeeAccounts, onAccountClick) }
    }

    PayPlanSheet(
        item = planPendingPayment,
        accounts = plansState.accounts,
        message = plansState.message,
        paid = plansState.paid,
        viewModel = plansViewModel,
        onEdit = onEditPlan,
        onDismiss = { planPendingPayment = null }
    )
}

/** La cifra que manda, directa sobre la página, y debajo la resta de la que sale. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AvailableHero(available: AvailableMoney) {
    Column(Modifier.padding(top = 20.dp)) {
        Text(
            text = stringResource(R.string.home_available),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        MoneyText(
            amount = formatCents(available.availableCents),
            color = if (available.availableCents < 0) MaterialTheme.finance.negative
            else MaterialTheme.colorScheme.onSurface
        )
        FlowRow(
            modifier = Modifier.padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            HeroTerm(stringResource(R.string.home_in_accounts), formatCents(available.inAccountsCents))
            HeroTerm(stringResource(R.string.home_committed), formatSignedCents(-available.committedCents))
            if (available.cardDebtCents > 0) {
                HeroTerm(stringResource(R.string.home_card_debt), formatSignedCents(-available.cardDebtCents))
            }
        }
    }
}

@Composable
private fun HeroTerm(label: String, amount: String) {
    Text(
        text = buildAnnotatedString {
            append("$label ")
            withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurface)) { append(amount) }
        },
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun MonthPulse(month: MonthlySummary, onSeeAnalysis: () -> Unit) {
    Column {
        SectionHeader(
            text = month.month.longLabel(),
            actionLabel = stringResource(R.string.nav_analysis),
            onAction = onSeeAnalysis
        )
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            PulseFigure(
                label = stringResource(R.string.income),
                cents = month.incomeCents,
                color = if (month.incomeCents > 0) MaterialTheme.finance.positive
                else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            PulseFigure(
                label = stringResource(R.string.expenses),
                cents = -month.expenseCents,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun PulseFigure(label: String, cents: Long, color: Color, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        AnimatedMoneyText(
            cents = cents,
            format = ::formatSignedCents,
            style = MaterialTheme.typography.headlineSmall,
            color = color
        )
    }
}

@Composable
private fun UpcomingSection(
    upcoming: UpcomingPayments,
    today: LocalDate,
    onSeePlans: () -> Unit,
    onPay: (planId: Long) -> Unit
) {
    Column {
        SectionHeader(
            text = stringResource(R.string.home_upcoming),
            actionLabel = stringResource(R.string.home_upcoming_all),
            onAction = onSeePlans
        )
        if (upcoming.count > 0) {
            Text(
                text = stringResource(
                    R.string.home_upcoming_summary,
                    upcoming.shown.size, upcoming.count, formatCents(upcoming.totalCents)
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (upcoming.notSubtractedCents > 0) {
                Text(
                    text = stringResource(
                        R.string.home_upcoming_not_subtracted, formatCents(upcoming.notSubtractedCents)
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (upcoming.count == 0) {
            Text(
                text = stringResource(R.string.home_upcoming_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        upcoming.shown.forEachIndexed { index, payment ->
            if (index > 0) RowDivider()
            PaymentRow(payment, today, onPay = { onPay(payment.plan.id) })
        }
    }
}

/** Un pendiente, como en una lista de tareas: tocarlo pide confirmar el pago. */
@Composable
private fun PaymentRow(payment: PendingPayment, today: LocalDate, onPay: () -> Unit) {
    AppRow(
        title = payment.plan.name,
        subtitle = payment.dueDate.dueLabel(today, LocalResources.current),
        subtitleColor = if (payment.dueDate.isBefore(today)) MaterialTheme.finance.negative
        else MaterialTheme.colorScheme.onSurfaceVariant,
        leading = { PayMark(paid = false) },
        onClickLabel = payDescription(payment.plan.type, payment.plan.name),
        onClick = onPay
    ) {
        Text(
            // Pagar la tarjeta mueve dinero entre cuentas propias: va sin signo, como una transferencia.
            text = if (payment.plan.type == PlanType.PAGO_TARJETA) formatCents(payment.plan.amountCents)
            else formatSignedCents(-payment.plan.amountCents),
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1
        )
    }
}

@Composable
private fun AccountsSection(
    accounts: List<AccountWithBalance>,
    onSeeAccounts: () -> Unit,
    onAccountClick: (Long) -> Unit
) {
    Column {
        SectionHeader(
            text = stringResource(R.string.nav_accounts),
            actionLabel = if (accounts.size > ACCOUNTS_SHOWN) stringResource(R.string.home_accounts_count, accounts.size)
            else stringResource(R.string.home_accounts_all),
            onAction = onSeeAccounts
        )
        accounts.take(ACCOUNTS_SHOWN).forEach { account ->
            AccountLine(account, onClick = { onAccountClick(account.id) })
        }
    }
}

@Composable
private fun AccountLine(account: AccountWithBalance, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .pressable(Radius.control, onClick = onClick)
            .heightIn(min = 48.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AccountDot(account.account.colorHex)
        Text(
            text = account.name,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = formatAccountBalance(account.type, account.balanceCents),
            style = MaterialTheme.typography.titleSmall,
            maxLines = 1
        )
    }
}
