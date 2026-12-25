package com.sowel.misfinanzas.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sowel.misfinanzas.MisFinanzasApplication
import com.sowel.misfinanzas.data.local.MovementEntity
import com.sowel.misfinanzas.data.local.MovementType
import com.sowel.misfinanzas.ui.components.GlassCard
import com.sowel.misfinanzas.ui.util.formatCents
import com.sowel.misfinanzas.ui.util.formatDateShort
import com.sowel.misfinanzas.ui.util.label
import com.sowel.misfinanzas.ui.viewmodel.AccountViewModel
import com.sowel.misfinanzas.ui.viewmodel.AccountViewModelFactory
import com.sowel.misfinanzas.ui.viewmodel.MovementViewModel
import com.sowel.misfinanzas.ui.viewmodel.MovementViewModelFactory
import dev.chrisbanes.haze.HazeState

@Composable
fun MovimientosScreen(workspaceId: Long, hazeState: HazeState, onAddMovement: () -> Unit) {
    val context = LocalContext.current
    val app = context.applicationContext as MisFinanzasApplication
    val movementViewModel: MovementViewModel = viewModel(
        factory = MovementViewModelFactory(app.container.movementRepository)
    )
    val accountViewModel: AccountViewModel = viewModel(
        factory = AccountViewModelFactory(app.container.accountRepository)
    )

    val movements by remember(workspaceId) { movementViewModel.movementsForWorkspace(workspaceId) }
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val accounts by remember(workspaceId) { accountViewModel.accountsForWorkspace(workspaceId) }
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val accountNameById = remember(accounts) { accounts.associate { it.id to it.name } }

    var movementPendingDelete by remember { mutableStateOf<MovementEntity?>(null) }

    val positiveColor = MaterialTheme.colorScheme.secondary
    val negativeColor = MaterialTheme.colorScheme.error
    val secondaryTextColor = MaterialTheme.colorScheme.onSurfaceVariant

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(text = "Movimientos", style = MaterialTheme.typography.headlineMedium)

            if (movements.isEmpty()) {
                GlassCard(hazeState = hazeState, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "No tienes movimientos todavía. Toca el botón + para registrar el primero.",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(24.dp)
                    )
                }
            } else {
                movements.forEach { movement ->
                    GlassCard(hazeState = hazeState, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(20.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = movement.productName
                                        ?: if (movement.type == MovementType.TRANSFERENCIA)
                                            "Transferencia → ${accountNameById[movement.destinationAccountId] ?: "?"}"
                                        else movement.type.label(),
                                    style = MaterialTheme.typography.titleMedium
                                )
                                if (movement.platform != null) {
                                    Text(text = movement.platform.label(), style = MaterialTheme.typography.bodyMedium, color = secondaryTextColor)
                                }
                                Text(text = formatDateShort(movement.date), style = MaterialTheme.typography.bodyMedium, color = secondaryTextColor)
                            }
                            Text(
                                text = formatCents(movement.amountCents),
                                style = MaterialTheme.typography.titleMedium,
                                color = if (movement.type == MovementType.GASTO) negativeColor else positiveColor
                            )
                            IconButton(onClick = { movementPendingDelete = movement }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Eliminar movimiento", tint = secondaryTextColor)
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onAddMovement,
            modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp)
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Agregar movimiento")
        }
    }

    movementPendingDelete?.let { movement ->
        AlertDialog(
            onDismissRequest = { movementPendingDelete = null },
            title = { Text("¿Eliminar movimiento?") },
            text = { Text("Esto también revierte el efecto en el saldo de la cuenta.") },
            confirmButton = {
                TextButton(onClick = {
                    movementViewModel.deleteMovement(movement) { movementPendingDelete = null }
                }) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { movementPendingDelete = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}