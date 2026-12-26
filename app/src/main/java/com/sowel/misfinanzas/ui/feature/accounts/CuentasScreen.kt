package com.sowel.misfinanzas.ui.feature.accounts

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sowel.misfinanzas.R
import com.sowel.misfinanzas.core.AppViewModelProvider
import com.sowel.misfinanzas.core.money.formatCents
import com.sowel.misfinanzas.data.local.entity.AccountType
import com.sowel.misfinanzas.data.local.entity.AccountWithBalance
import com.sowel.misfinanzas.ui.components.AccountMark
import com.sowel.misfinanzas.ui.components.AddAction
import com.sowel.misfinanzas.ui.components.AppListScreen
import com.sowel.misfinanzas.ui.components.AppRow
import com.sowel.misfinanzas.ui.components.EmptyState
import com.sowel.misfinanzas.ui.components.MoneyText
import com.sowel.misfinanzas.ui.components.RowDivider
import com.sowel.misfinanzas.ui.components.SectionHeader
import com.sowel.misfinanzas.ui.util.availabilityLabel
import com.sowel.misfinanzas.ui.util.formatAccountBalance
import com.sowel.misfinanzas.ui.util.label
import com.sowel.misfinanzas.ui.util.yieldLabel

/** Qué se puede hacer con el dinero de una cuenta: gastarlo ya, esperar o pagarlo. */
private enum class AccountGroup(@param:StringRes val title: Int) {
    LIQUID(R.string.accounts_group_liquid),
    INVESTMENT(R.string.accounts_group_investment),
    CREDIT(R.string.accounts_group_credit)
}

private val AccountType.group: AccountGroup
    get() = when {
        isLiquid -> AccountGroup.LIQUID
        isDebt -> AccountGroup.CREDIT
        else -> AccountGroup.INVESTMENT
    }

@Composable
fun CuentasScreen(
    workspaceId: Long,
    onAddAccount: () -> Unit,
    onAccountClick: (Long) -> Unit
) {
    val accountViewModel: AccountViewModel = viewModel(
        factory = AppViewModelProvider.Factory
    )

    // null mientras carga, para no enseñar un instante el estado vacío.
    val loaded by remember(workspaceId) { accountViewModel.accountsForWorkspace(workspaceId) }
        .collectAsStateWithLifecycle(initialValue = null)

    AppListScreen(
        title = stringResource(R.string.nav_accounts),
        addAction = AddAction(stringResource(R.string.account_add), onAddAccount)
    ) {
        val accounts = loaded ?: return@AppListScreen
        if (accounts.isEmpty()) {
            item(key = "empty") {
                EmptyState(stringResource(R.string.accounts_empty))
            }
            return@AppListScreen
        }

        // Con una sola cuenta el total repetiría su saldo.
        if (accounts.size > 1) {
            item(key = "netWorth") { NetWorth(accounts.sumOf { it.balanceCents }) }
        }

        accounts.groupBy { it.type.group }.toSortedMap().forEach { (group, members) ->
            item(key = group.name) {
                SectionHeader(
                    text = stringResource(group.title),
                    amount = if (members.size > 1) {
                        // El tipo solo decide si el saldo se lee como deuda.
                        formatAccountBalance(members.first().type, members.sumOf { it.balanceCents })
                    } else {
                        null
                    }
                )
            }
            itemsIndexed(members, key = { _, account -> account.id }) { index, account ->
                if (index > 0) RowDivider()
                AccountRow(account, onClick = { onAccountClick(account.id) })
            }
        }
    }
}

@Composable
private fun NetWorth(totalCents: Long) {
    Column(Modifier.padding(top = 12.dp)) {
        Text(
            text = stringResource(R.string.accounts_net_worth),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        MoneyText(formatCents(totalCents), style = MaterialTheme.typography.displaySmall)
    }
}

@Composable
private fun AccountRow(account: AccountWithBalance, onClick: () -> Unit) {
    // En Inversión y Crédito el tipo ya lo dice el título del grupo; en "Efectivo", el nombre.
    val type = account.type.label().takeIf { account.type.isLiquid && !it.equals(account.name, ignoreCase = true) }
    AppRow(
        title = account.name,
        subtitle = listOfNotNull(type, account.yieldLabel(), account.availabilityLabel())
            .joinToString(" · ").ifEmpty { null },
        leading = { AccountMark(account.account.icon, account.account.colorHex) },
        onClick = onClick
    ) {
        Text(
            text = formatAccountBalance(account.type, account.balanceCents),
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1
        )
    }
}
