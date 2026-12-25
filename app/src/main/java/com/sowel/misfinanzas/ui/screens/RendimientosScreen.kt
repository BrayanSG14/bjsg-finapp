package com.sowel.misfinanzas.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.sowel.misfinanzas.ui.components.GlassCard
import com.sowel.misfinanzas.ui.util.formatCents
import com.sowel.misfinanzas.ui.viewmodel.YieldViewModel
import com.sowel.misfinanzas.ui.viewmodel.YieldViewModelFactory
import dev.chrisbanes.haze.HazeState

@Composable
fun RendimientosScreen(workspaceId: Long, hazeState: HazeState) {
    val context = LocalContext.current
    val app = context.applicationContext as MisFinanzasApplication
    val yieldViewModel: YieldViewModel = viewModel(
        factory = YieldViewModelFactory(app.container.accountRepository)
    )

    val projection by remember(workspaceId) { yieldViewModel.projectionForWorkspace(workspaceId) }
        .collectAsStateWithLifecycle()
    val accounts by remember(workspaceId) { yieldViewModel.accountsForWorkspace(workspaceId) }
        .collectAsStateWithLifecycle(initialValue = emptyList())

    val yieldAccounts = remember(accounts) { accounts.filter { it.generatesYield && it.annualYieldRateBasisPoints != null } }
    val goldColor = MaterialTheme.colorScheme.tertiary

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = "Rendimientos", style = MaterialTheme.typography.headlineMedium)

        val p = projection
        if (p == null) {
            GlassCard(hazeState = hazeState, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Ninguna de tus cuentas en este espacio genera rendimiento todavía.",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(24.dp)
                )
            }
        } else {
            GlassCard(hazeState = hazeState, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "Tasa promedio ponderada", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = "${"%.2f".format(p.weightedAverageRatePercent)}% anual",
                        style = MaterialTheme.typography.displayLarge,
                        color = goldColor
                    )
                    Text(text = "Sobre ${formatCents(p.totalYieldGeneratingCents)}", style = MaterialTheme.typography.bodyMedium)
                }
            }

            Text(text = "Proyección (sin nuevos depósitos)", style = MaterialTheme.typography.headlineMedium)
            GlassCard(hazeState = hazeState, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ProjectionRow(label = "En 1 año", amountCents = p.projectionOneYearCents)
                    ProjectionRow(label = "En 5 años", amountCents = p.projectionFiveYearsCents)
                    ProjectionRow(label = "En 10 años", amountCents = p.projectionTenYearsCents)
                }
            }
            Text(
                text = "Estimado con interés compuesto anual, asumiendo que la tasa se mantiene y no agregas ni retiras dinero. No es una garantía.",
                style = MaterialTheme.typography.bodyMedium
            )

            Text(text = "Tus cuentas con rendimiento", style = MaterialTheme.typography.headlineMedium)
            yieldAccounts.forEach { account ->
                GlassCard(hazeState = hazeState, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(20.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = account.name, style = MaterialTheme.typography.titleMedium)
                            Text(text = formatCents(account.balanceCents), style = MaterialTheme.typography.bodyMedium)
                        }
                        Text(
                            text = "${account.annualYieldRateBasisPoints!! / 100.0}%",
                            style = MaterialTheme.typography.titleMedium,
                            color = goldColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProjectionRow(label: String, amountCents: Long) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge)
        Text(text = formatCents(amountCents), style = MaterialTheme.typography.titleMedium)
    }
}