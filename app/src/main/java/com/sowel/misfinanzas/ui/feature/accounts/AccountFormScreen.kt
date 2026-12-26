package com.sowel.misfinanzas.ui.feature.accounts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sowel.misfinanzas.R
import com.sowel.misfinanzas.core.AppViewModelProvider
import com.sowel.misfinanzas.data.local.entity.AccountEntity
import com.sowel.misfinanzas.data.local.entity.AccountType
import com.sowel.misfinanzas.data.local.entity.AccountWithBalance
import com.sowel.misfinanzas.ui.components.AppRow
import com.sowel.misfinanzas.ui.components.AppScrollScreen
import com.sowel.misfinanzas.ui.components.AppSwitch
import com.sowel.misfinanzas.ui.components.AppTextField
import com.sowel.misfinanzas.ui.components.ChoiceField
import com.sowel.misfinanzas.ui.components.MoneyField
import com.sowel.misfinanzas.ui.components.PrimaryButton
import com.sowel.misfinanzas.ui.components.RowDivider
import com.sowel.misfinanzas.ui.components.SecondaryButton
import com.sowel.misfinanzas.ui.components.glass.ConfirmSheet
import com.sowel.misfinanzas.ui.theme.Spacing
import com.sowel.misfinanzas.ui.util.defaultColorHex
import com.sowel.misfinanzas.ui.util.defaultIcon
import com.sowel.misfinanzas.ui.util.formatAccountBalance
import com.sowel.misfinanzas.ui.util.formatSignedCents
import com.sowel.misfinanzas.ui.util.label
import kotlin.math.roundToInt

@Composable
fun AccountFormScreen(
    workspaceId: Long,
    accountId: Long?,
    onDone: () -> Unit,
    onArchived: () -> Unit = onDone
) {
    val accountViewModel: AccountViewModel = viewModel(
        factory = AppViewModelProvider.Factory
    )

    val existingAccount by if (accountId != null) {
        remember(accountId) { accountViewModel.accountById(accountId) }.collectAsStateWithLifecycle(initialValue = null)
    } else {
        remember { mutableStateOf<AccountWithBalance?>(null) }
    }

    var name by rememberSaveable { mutableStateOf("") }
    var selectedType by rememberSaveable { mutableStateOf(AccountType.BANCO) }
    var balanceText by rememberSaveable { mutableStateOf("") }
    var generatesYield by rememberSaveable { mutableStateOf(false) }
    var yieldRateText by rememberSaveable { mutableStateOf("") }
    // null mientras el interruptor siga lo normal para el tipo elegido.
    var includeChoice by rememberSaveable { mutableStateOf<Boolean?>(null) }
    // Saldo que tenía la cuenta al abrir el formulario; null mientras carga o si es nueva.
    var loadedBalanceCents by rememberSaveable { mutableStateOf<Long?>(null) }
    var confirmArchive by rememberSaveable { mutableStateOf(false) }

    var showNameError by rememberSaveable { mutableStateOf(false) }
    val nameFocus = remember { FocusRequester() }

    LaunchedEffect(existingAccount) {
        val account = existingAccount
        if (account != null && loadedBalanceCents == null) {
            name = account.name
            selectedType = account.type
            balanceText = balanceToInput(account.balanceCents, account.type.isDebt)
            includeChoice = account.account.includeInAvailable.takeIf { it != account.type.isLiquid }
            generatesYield = account.generatesYield
            yieldRateText = account.annualYieldRateBasisPoints?.let { (it / 100.0).toString() } ?: ""
            loadedBalanceCents = account.balanceCents
        }
    }

    val isDebt = selectedType.isDebt
    val includeInAvailable = !isDebt && (includeChoice ?: selectedType.isLiquid)
    val unchangedBalanceCents = loadedBalanceCents?.takeIf { balanceText == balanceToInput(it, isDebt) }
    val balanceCentsToSave = inputToBalance(balanceText, loadedBalanceCents, isDebt)
    // Al editar, no se puede guardar antes de que la cuenta termine de cargar. Una cuenta con un tipo
    // anterior se clasifica antes de guardarla.
    val canSave = balanceCentsToSave != null && !selectedType.isLegacy &&
            (accountId == null || loadedBalanceCents != null)
    val adjustmentCents = loadedBalanceCents?.let { loaded -> balanceCentsToSave?.minus(loaded) } ?: 0L

    AppScrollScreen(
        title = stringResource(if (accountId == null) R.string.account_new else R.string.account_edit),
        itemSpacing = Spacing.field
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            MoneyField(
                value = balanceText,
                onValueChange = { balanceText = it },
                label = stringResource(
                    when {
                        isDebt && accountId == null -> R.string.account_field_opening_debt
                        isDebt -> R.string.account_field_debt
                        accountId == null -> R.string.account_field_opening_balance
                        else -> R.string.account_field_balance
                    }
                ),
                validate = unchangedBalanceCents == null,
                allowZero = true,
                autoFocus = accountId == null
            )
            if (adjustmentCents != 0L) {
                FormNote(stringResource(R.string.account_adjustment_note, formatSignedCents(adjustmentCents)))
            }
        }

        AppTextField(
            value = name,
            onValueChange = { name = it },
            label = stringResource(R.string.account_field_name),
            singleLine = true,
            errorText = stringResource(R.string.name_required).takeIf { showNameError && name.isBlank() },
            modifier = Modifier.focusRequester(nameFocus)
        )

        Column {
            ChoiceField(
                label = stringResource(R.string.account_field_type),
                options = AccountType.selectable,
                isSelected = { it == selectedType },
                optionLabel = { it.label() },
                onSelect = { type ->
                    balanceText = inputAfterTypeChange(balanceText, loadedBalanceCents, isDebt, type.isDebt)
                    selectedType = type
                }
            )
            val typeNote = when {
                selectedType.isLegacy -> R.string.account_type_pending
                selectedType == AccountType.TARJETA_CREDITO -> R.string.account_card_note
                selectedType == AccountType.PRESTAMO -> R.string.account_loan_note
                else -> null
            }
            if (typeNote != null) FormNote(stringResource(typeNote), Modifier.padding(top = 4.dp))
        }

        if (!isDebt) {
            Column {
                RowDivider()
                AppRow(title = stringResource(R.string.account_include_available)) {
                    AppSwitch(checked = includeInAvailable, onCheckedChange = { includeChoice = it })
                }
                RowDivider()
                AppRow(title = stringResource(R.string.account_generates_yield)) {
                    AppSwitch(checked = generatesYield, onCheckedChange = { generatesYield = it })
                }
                if (generatesYield) {
                    AppTextField(
                        value = yieldRateText,
                        onValueChange = { yieldRateText = it },
                        label = stringResource(R.string.account_field_rate),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    // Avisa, pero deja guardar: la tasa se puede agregar después.
                    if ((yieldRateText.toDoubleOrNull() ?: 0.0) <= 0.0) {
                        FormNote(stringResource(R.string.account_rate_missing), Modifier.padding(top = 4.dp))
                    }
                }
            }
        }

        PrimaryButton(
            text = stringResource(if (accountId == null) R.string.account_save else R.string.action_save_changes),
            onClick = {
                val balanceCents = balanceCentsToSave ?: return@PrimaryButton
                if (name.isBlank()) {
                    showNameError = true
                    // Pedir el foco también lo trae a la vista.
                    nameFocus.requestFocus()
                    return@PrimaryButton
                }
                val yieldRatePercent = yieldRateText.toDoubleOrNull()?.takeIf { it.isFinite() }
                val yields = generatesYield && !isDebt
                val yieldBasisPoints = if (yields && yieldRatePercent != null) (yieldRatePercent * 100).roundToInt() else null

                val existing = existingAccount?.account
                if (existing != null) {
                    accountViewModel.updateAccount(
                        existing.copy(
                            name = name.trim(),
                            type = selectedType,
                            generatesYield = yields,
                            annualYieldRateBasisPoints = yieldBasisPoints,
                            colorHex = selectedType.defaultColorHex(),
                            icon = selectedType.defaultIcon(),
                            includeInAvailable = includeInAvailable
                        ),
                        targetBalanceCents = balanceCents.takeIf { unchangedBalanceCents == null },
                        onDone = onDone
                    )
                } else {
                    accountViewModel.addAccount(
                        AccountEntity(
                            workspaceId = workspaceId,
                            name = name.trim(),
                            type = selectedType,
                            openingBalanceCents = balanceCents,
                            generatesYield = yields,
                            annualYieldRateBasisPoints = yieldBasisPoints,
                            colorHex = selectedType.defaultColorHex(),
                            icon = selectedType.defaultIcon(),
                            createdAt = System.currentTimeMillis(),
                            includeInAvailable = includeInAvailable
                        ),
                        onDone = onDone
                    )
                }
            },
            enabled = canSave,
            modifier = Modifier.fillMaxWidth()
        )

        if (existingAccount != null) {
            SecondaryButton(
                text = stringResource(R.string.account_archive),
                onClick = { confirmArchive = true },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    val accountToArchive = existingAccount
    if (confirmArchive && accountToArchive != null) {
        val balance = formatAccountBalance(accountToArchive.type, accountToArchive.balanceCents)
        ConfirmSheet(
            title = stringResource(R.string.account_archive_title, accountToArchive.name),
            text = stringResource(R.string.account_archive_body, balance),
            confirmLabel = stringResource(R.string.action_archive),
            onConfirm = { accountViewModel.archiveAccount(accountToArchive.id, onArchived) },
            onDismiss = { confirmArchive = false }
        )
    }
}

/** Consecuencia de lo que se está escribiendo, junto al campo que la causa. */
@Composable
private fun FormNote(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
    )
}
