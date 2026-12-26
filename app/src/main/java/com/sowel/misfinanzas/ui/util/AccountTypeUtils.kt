package com.sowel.misfinanzas.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.sowel.misfinanzas.R
import com.sowel.misfinanzas.core.money.formatCents
import com.sowel.misfinanzas.core.money.formatRate
import com.sowel.misfinanzas.data.local.entity.AccountType
import com.sowel.misfinanzas.data.local.entity.AccountWithBalance
import com.sowel.misfinanzas.data.local.entity.CategoryType

// Estos colores se guardan con la cuenta o la categoría; no son tokens de la interfaz.

fun AccountType.defaultColorHex(): String = when (this) {
    AccountType.BANCO -> "#6C5CE7"
    AccountType.EFECTIVO -> "#00D9A3"
    AccountType.INVERSION -> "#FFB800"
    AccountType.TARJETA_CREDITO, AccountType.TARJETA -> "#FF6B6B"
    AccountType.PRESTAMO, AccountType.CREDITO -> "#FF8A5C"
    AccountType.OTRA -> "#A0A6B8"
}

fun CategoryType.defaultColorHex(): String = when (this) {
    CategoryType.GASTO -> "#FF6B6B"
    CategoryType.INGRESO -> "#00D9A3"
}

fun AccountType.defaultIcon(): String = when (this) {
    AccountType.BANCO -> "account_balance"
    AccountType.EFECTIVO -> "payments"
    AccountType.INVERSION -> "trending_up"
    AccountType.TARJETA_CREDITO, AccountType.TARJETA -> "credit_card"
    AccountType.PRESTAMO, AccountType.CREDITO -> "credit_score"
    AccountType.OTRA -> "more_horiz"
}

@Composable
fun AccountType.label(): String = stringResource(
    when (this) {
        AccountType.BANCO -> R.string.account_bank
        AccountType.EFECTIVO -> R.string.account_cash
        AccountType.INVERSION -> R.string.account_investment
        AccountType.TARJETA_CREDITO -> R.string.account_credit_card
        AccountType.PRESTAMO -> R.string.account_loan
        AccountType.TARJETA -> R.string.account_card_unclassified
        AccountType.CREDITO -> R.string.account_credit_unclassified
        AccountType.OTRA -> R.string.account_other
    }
)

/** En las deudas el signo se traduce a palabras: un saldo negativo es lo que se debe. */
@Composable
fun formatAccountBalance(type: AccountType, balanceCents: Long): String = when {
    !type.isDebt -> formatCents(balanceCents)
    balanceCents < 0 -> stringResource(R.string.account_debt_amount, formatCents(-balanceCents))
    balanceCents > 0 -> stringResource(R.string.account_in_favor_amount, formatCents(balanceCents))
    else -> stringResource(R.string.account_no_debt)
}

/** Dice que una cuenta se aparta de lo normal en "Puedes gastar"; null si sigue a su tipo. */
@Composable
fun AccountWithBalance.availabilityLabel(): String? = when {
    type.isDebt || account.includeInAvailable == type.isLiquid -> null
    account.includeInAvailable -> stringResource(R.string.account_inside_available)
    else -> stringResource(R.string.account_outside_available)
}

/** "7.5% anual", o null si la cuenta no genera rendimiento. */
@Composable
fun AccountWithBalance.yieldLabel(): String? =
    annualYieldRateBasisPoints?.takeIf { generatesYield }
        ?.let { stringResource(R.string.account_yield, formatRate(it / 100.0)) }
