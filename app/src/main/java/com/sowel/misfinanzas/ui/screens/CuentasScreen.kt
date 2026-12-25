package com.sowel.misfinanzas.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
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
import com.sowel.misfinanzas.ui.components.GlassCard
import com.sowel.misfinanzas.ui.util.formatCents
import com.sowel.misfinanzas.ui.util.label
import com.sowel.misfinanzas.ui.viewmodel.AccountViewModel
import com.sowel.misfinanzas.ui.viewmodel.AccountViewModelFactory
import dev.chrisbanes.haze.HazeState

@Composable
fun CuentasScreen(
    workspaceId: Long,
    hazeState: HazeState,
    onAddAccount: () -> Unit,
    onAccountClick: (Long) -> Unit
) {
    val context = LocalContext.current
    val app = context.applicationContext as MisFinanzasApplication
    val accountViewModel: AccountViewModel = viewModel(
        factory = AccountViewModelFactory(app.container.accountRepository)
    )

    val accounts by remember(workspaceId) { accountViewModel.accountsForWorkspace(workspaceId) }
        .collectAsStateWithLifecycle(initialValue = emptyList())

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(text = "Cuentas", style = MaterialTheme.typography.headlineMedium)

            if (accounts.isEmpty()) {
                GlassCard(hazeState = hazeState, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "No tienes cuentas todavía. Toca el botón + para crear la primera.",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(24.dp)
                    )
                }
            } else {
                accounts.forEach { account ->
                    GlassCard(
                        hazeState = hazeState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onAccountClick(account.id) }
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(text = account.name, style = MaterialTheme.typography.titleMedium)
                            Text(text = account.type.label(), style = MaterialTheme.typography.bodyMedium)
                            Text(text = formatCents(account.balanceCents), style = MaterialTheme.typography.headlineMedium)
                            if (account.generatesYield && account.annualYieldRateBasisPoints != null) {
                                Text(
                                    text = "Rendimiento: ${account.annualYieldRateBasisPoints / 100.0}% anual",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onAddAccount,
            modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp)
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Agregar cuenta")
        }
    }
}