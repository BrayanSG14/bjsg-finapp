package com.sowel.misfinanzas.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sowel.misfinanzas.MisFinanzasApplication
import com.sowel.misfinanzas.data.local.AccountEntity
import com.sowel.misfinanzas.data.local.AccountType
import com.sowel.misfinanzas.ui.util.defaultColorHex
import com.sowel.misfinanzas.ui.util.defaultIcon
import com.sowel.misfinanzas.ui.util.label
import com.sowel.misfinanzas.ui.viewmodel.AccountViewModel
import com.sowel.misfinanzas.ui.viewmodel.AccountViewModelFactory

@Composable
fun AccountFormScreen(workspaceId: Long, accountId: Long?, onDone: () -> Unit) {
    val context = LocalContext.current
    val app = context.applicationContext as MisFinanzasApplication
    val accountViewModel: AccountViewModel = viewModel(
        factory = AccountViewModelFactory(app.container.accountRepository)
    )

    val existingAccount by if (accountId != null) {
        remember(accountId) { accountViewModel.accountById(accountId) }.collectAsStateWithLifecycle(initialValue = null)
    } else {
        remember { mutableStateOf<AccountEntity?>(null) }
    }

    var name by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(AccountType.BANCO) }
    var balanceText by remember { mutableStateOf("") }
    var generatesYield by remember { mutableStateOf(false) }
    var yieldRateText by remember { mutableStateOf("") }
    var loadedExisting by remember { mutableStateOf(false) }

    LaunchedEffect(existingAccount) {
        val account = existingAccount
        if (account != null && !loadedExisting) {
            name = account.name
            selectedType = account.type
            balanceText = (account.balanceCents / 100.0).toString()
            generatesYield = account.generatesYield
            yieldRateText = account.annualYieldRateBasisPoints?.let { (it / 100.0).toString() } ?: ""
            loadedExisting = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = if (accountId == null) "Nueva cuenta" else "Editar cuenta",
            style = MaterialTheme.typography.headlineMedium
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nombre de la cuenta") },
            modifier = Modifier.fillMaxWidth()
        )

        Text(text = "Tipo de cuenta", style = MaterialTheme.typography.bodyMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AccountType.entries.forEach { type ->
                FilterChip(
                    selected = selectedType == type,
                    onClick = { selectedType = type },
                    label = { Text(type.label()) }
                )
            }
        }

        OutlinedTextField(
            value = balanceText,
            onValueChange = { balanceText = it },
            label = { Text(if (accountId == null) "Saldo inicial (MXN)" else "Saldo (MXN)") },
            modifier = Modifier.fillMaxWidth()
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = "¿Genera rendimiento?", style = MaterialTheme.typography.bodyLarge)
            Switch(checked = generatesYield, onCheckedChange = { generatesYield = it })
        }

        if (generatesYield) {
            OutlinedTextField(
                value = yieldRateText,
                onValueChange = { yieldRateText = it },
                label = { Text("Tasa anual (%)") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        Button(
            onClick = {
                val balancePesos = balanceText.toDoubleOrNull() ?: 0.0
                val yieldRatePercent = yieldRateText.toDoubleOrNull()
                val balanceCents = (balancePesos * 100).toLong()
                val yieldBasisPoints = if (generatesYield && yieldRatePercent != null) (yieldRatePercent * 100).toInt() else null

                val existing = existingAccount
                if (existing != null) {
                    accountViewModel.updateAccount(
                        existing.copy(
                            name = name.ifBlank { "Sin nombre" },
                            type = selectedType,
                            balanceCents = balanceCents,
                            generatesYield = generatesYield,
                            annualYieldRateBasisPoints = yieldBasisPoints,
                            colorHex = selectedType.defaultColorHex(),
                            icon = selectedType.defaultIcon()
                        ),
                        onDone = onDone
                    )
                } else {
                    accountViewModel.addAccount(
                        AccountEntity(
                            workspaceId = workspaceId,
                            name = name.ifBlank { "Sin nombre" },
                            type = selectedType,
                            balanceCents = balanceCents,
                            generatesYield = generatesYield,
                            annualYieldRateBasisPoints = yieldBasisPoints,
                            colorHex = selectedType.defaultColorHex(),
                            icon = selectedType.defaultIcon(),
                            createdAt = System.currentTimeMillis()
                        ),
                        onDone = onDone
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (accountId == null) "Guardar cuenta" else "Guardar cambios")
        }

        if (existingAccount != null) {
            OutlinedButton(
                onClick = { existingAccount?.let { accountViewModel.deleteAccount(it, onDone) } },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Eliminar cuenta")
            }
        }
    }
}