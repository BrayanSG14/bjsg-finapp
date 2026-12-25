package com.sowel.misfinanzas.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sowel.misfinanzas.MisFinanzasApplication
import com.sowel.misfinanzas.data.local.MovementType
import com.sowel.misfinanzas.ui.components.GlassCard
import com.sowel.misfinanzas.ui.components.SimpleLineChart
import com.sowel.misfinanzas.ui.util.calculateBalanceHistory
import com.sowel.misfinanzas.ui.util.formatCents
import com.sowel.misfinanzas.ui.util.formatDateShort
import com.sowel.misfinanzas.ui.util.label
import com.sowel.misfinanzas.ui.viewmodel.AccountViewModel
import com.sowel.misfinanzas.ui.viewmodel.AccountViewModelFactory
import com.sowel.misfinanzas.ui.viewmodel.MovementViewModel
import com.sowel.misfinanzas.ui.viewmodel.MovementViewModelFactory
import dev.chrisbanes.haze.HazeState

@Composable
fun AccountDetailScreen(accountId: Long, hazeState: HazeState, onEdit: () -> Unit) {
    val context = LocalContext.current
    val app = context.applicationContext as MisFinanzasApplication
    val accountViewModel: AccountViewModel = viewModel(
        factory = AccountViewModelFactory(app.container.accountRepository)
    )
    val movementViewModel: MovementViewModel = viewModel(
        factory = MovementViewModelFactory(app.container.movementRepository)
    )

    val account by remember(accountId) { accountViewModel.accountById(accountId) }
        .collectAsStateWithLifecycle(initialValue = null)
    val movements by remember(accountId) { movementViewModel.movementsForAccount(accountId) }
        .collectAsStateWithLifecycle(initialValue = emptyList())

    val balanceHistory = remember(movements, account) {
        account?.let { acc -> calculateBalanceHistory(movements, accountId, acc.balanceCents) } ?: emptyList()
    }

    val positiveColor = MaterialTheme.colorScheme.secondary
    val negativeColor = MaterialTheme.colorScheme.error
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
    val secondaryTextColor = MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        account?.let { acc ->
            GlassCard(hazeState = hazeState, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = acc.name, style = MaterialTheme.typography.bodyMedium)
                    Text(text = formatCents(acc.balanceCents), style = MaterialTheme.typography.displayLarge)
                    if (acc.generatesYield && acc.annualYieldRateBasisPoints != null) {
                        Text(
                            text = "Rendimiento: ${acc.annualYieldRateBasisPoints / 100.0}% anual",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Button(onClick = onEdit) {
                        Text("Editar cuenta")
                    }
                }
            }
        }

        if (balanceHistory.size >= 2) {
            GlassCard(hazeState = hazeState, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(text = "Evolución del saldo", style = MaterialTheme.typography.titleMedium)
                    SimpleLineChart(
                        points = balanceHistory.map { it / 100f },
                        lineColor = onSurfaceColor,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .padding(top = 12.dp)
                    )
                }
            }
        }

        Text(text = "Historial", style = MaterialTheme.typography.headlineMedium)

        if (movements.isEmpty()) {
            GlassCard(hazeState = hazeState, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Esta cuenta aún no tiene movimientos.",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(24.dp)
                )
            }
        } else {
            movements.forEach { movement ->
                val isOutgoing = when (movement.type) {
                    MovementType.GASTO -> true
                    MovementType.INGRESO -> false
                    MovementType.TRANSFERENCIA -> movement.accountId == accountId
                }
                GlassCard(hazeState = hazeState, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(20.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = movement.productName ?: movement.type.label(),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(text = formatDateShort(movement.date), style = MaterialTheme.typography.bodyMedium, color = secondaryTextColor)
                        }
                        Text(
                            text = formatCents(movement.amountCents),
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isOutgoing) negativeColor else positiveColor
                        )
                    }
                }
            }
        }
    }
}