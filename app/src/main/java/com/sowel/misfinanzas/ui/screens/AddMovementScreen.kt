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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.sowel.misfinanzas.data.local.CategoryType
import com.sowel.misfinanzas.data.local.MovementEntity
import com.sowel.misfinanzas.data.local.MovementType
import com.sowel.misfinanzas.data.local.OnlinePlatform
import com.sowel.misfinanzas.ui.util.label
import com.sowel.misfinanzas.ui.viewmodel.AccountViewModel
import com.sowel.misfinanzas.ui.viewmodel.AccountViewModelFactory
import com.sowel.misfinanzas.ui.viewmodel.CategoryViewModel
import com.sowel.misfinanzas.ui.viewmodel.CategoryViewModelFactory
import com.sowel.misfinanzas.ui.viewmodel.MovementViewModel
import com.sowel.misfinanzas.ui.viewmodel.MovementViewModelFactory

@Composable
fun AddMovementScreen(workspaceId: Long, onSaved: () -> Unit) {
    val context = LocalContext.current
    val app = context.applicationContext as MisFinanzasApplication
    val movementViewModel: MovementViewModel = viewModel(
        factory = MovementViewModelFactory(app.container.movementRepository)
    )
    val accountViewModel: AccountViewModel = viewModel(
        factory = AccountViewModelFactory(app.container.accountRepository)
    )
    val categoryViewModel: CategoryViewModel = viewModel(
        factory = CategoryViewModelFactory(app.container.categoryRepository)
    )

    val accounts by remember(workspaceId) { accountViewModel.accountsForWorkspace(workspaceId) }
        .collectAsStateWithLifecycle(initialValue = emptyList())

    var movementType by remember { mutableStateOf(MovementType.GASTO) }
    var selectedAccountId by remember { mutableStateOf<Long?>(null) }
    var selectedDestinationAccountId by remember { mutableStateOf<Long?>(null) }
    var selectedCategoryId by remember { mutableStateOf<Long?>(null) }
    var amountText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var isOnlinePurchase by remember { mutableStateOf(false) }
    var selectedPlatform by remember { mutableStateOf<OnlinePlatform?>(null) }
    var productName by remember { mutableStateOf("") }

    val categories by remember(workspaceId, movementType) {
        categoryViewModel.categoriesForWorkspace(
            workspaceId,
            if (movementType == MovementType.INGRESO) CategoryType.INGRESO else CategoryType.GASTO
        )
    }.collectAsStateWithLifecycle(initialValue = emptyList())

    val isValid = selectedAccountId != null &&
            amountText.toDoubleOrNull() != null &&
            (movementType != MovementType.TRANSFERENCIA || selectedDestinationAccountId != null) &&
            (movementType == MovementType.TRANSFERENCIA || selectedCategoryId != null)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = "Nuevo movimiento", style = MaterialTheme.typography.headlineMedium)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = movementType == MovementType.GASTO,
                onClick = {
                    movementType = MovementType.GASTO
                    selectedCategoryId = null
                    selectedDestinationAccountId = null
                },
                label = { Text("Gasto") }
            )
            FilterChip(
                selected = movementType == MovementType.INGRESO,
                onClick = {
                    movementType = MovementType.INGRESO
                    selectedCategoryId = null
                    selectedDestinationAccountId = null
                    isOnlinePurchase = false
                },
                label = { Text("Ingreso") }
            )
            FilterChip(
                selected = movementType == MovementType.TRANSFERENCIA,
                onClick = {
                    movementType = MovementType.TRANSFERENCIA
                    selectedCategoryId = null
                    isOnlinePurchase = false
                },
                label = { Text("Transferencia") }
            )
        }

        Text(
            text = if (movementType == MovementType.TRANSFERENCIA) "Cuenta origen" else "Cuenta",
            style = MaterialTheme.typography.bodyMedium
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            accounts.forEach { account ->
                FilterChip(
                    selected = selectedAccountId == account.id,
                    onClick = { selectedAccountId = account.id },
                    label = { Text(account.name) }
                )
            }
        }

        if (movementType == MovementType.TRANSFERENCIA) {
            Text(text = "Cuenta destino", style = MaterialTheme.typography.bodyMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                accounts.filter { it.id != selectedAccountId }.forEach { account ->
                    FilterChip(
                        selected = selectedDestinationAccountId == account.id,
                        onClick = { selectedDestinationAccountId = account.id },
                        label = { Text(account.name) }
                    )
                }
            }
        } else {
            Text(text = "Categoría", style = MaterialTheme.typography.bodyMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                categories.forEach { category ->
                    FilterChip(
                        selected = selectedCategoryId == category.id,
                        onClick = { selectedCategoryId = category.id },
                        label = { Text(category.name) }
                    )
                }
            }
        }

        if (movementType == MovementType.GASTO) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = "¿Es una compra en línea?", style = MaterialTheme.typography.bodyLarge)
                Switch(checked = isOnlinePurchase, onCheckedChange = { isOnlinePurchase = it })
            }

            if (isOnlinePurchase) {
                Text(text = "Plataforma", style = MaterialTheme.typography.bodyMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OnlinePlatform.entries.forEach { platform ->
                        FilterChip(
                            selected = selectedPlatform == platform,
                            onClick = { selectedPlatform = platform },
                            label = { Text(platform.label()) }
                        )
                    }
                }
                OutlinedTextField(
                    value = productName,
                    onValueChange = { productName = it },
                    label = { Text("Producto") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        OutlinedTextField(
            value = amountText,
            onValueChange = { amountText = it },
            label = { Text("Monto (MXN)") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            label = { Text("Nota (opcional)") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                val accountId = selectedAccountId ?: return@Button
                val amountPesos = amountText.toDoubleOrNull() ?: return@Button

                movementViewModel.addMovement(
                    MovementEntity(
                        workspaceId = workspaceId,
                        type = movementType,
                        accountId = accountId,
                        destinationAccountId = if (movementType == MovementType.TRANSFERENCIA) selectedDestinationAccountId else null,
                        categoryId = selectedCategoryId,
                        amountCents = (amountPesos * 100).toLong(),
                        date = System.currentTimeMillis(),
                        platform = if (isOnlinePurchase) selectedPlatform else null,
                        productName = if (isOnlinePurchase) productName.ifBlank { null } else null,
                        note = note.ifBlank { null }
                    ),
                    onDone = onSaved
                )
            },
            enabled = isValid,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Guardar movimiento")
        }
    }
}