package com.sowel.misfinanzas.ui.util

import com.sowel.misfinanzas.data.local.AccountType

fun AccountType.defaultColorHex(): String = when (this) {
    AccountType.BANCO -> "#6C5CE7"
    AccountType.EFECTIVO -> "#00D9A3"
    AccountType.INVERSION -> "#FFB800"
    AccountType.TARJETA -> "#FF6B6B"
    AccountType.OTRA -> "#A0A6B8"
}

fun AccountType.defaultIcon(): String = when (this) {
    AccountType.BANCO -> "account_balance"
    AccountType.EFECTIVO -> "payments"
    AccountType.INVERSION -> "trending_up"
    AccountType.TARJETA -> "credit_card"
    AccountType.OTRA -> "more_horiz"
}

fun AccountType.label(): String = when (this) {
    AccountType.BANCO -> "Banco"
    AccountType.EFECTIVO -> "Efectivo"
    AccountType.INVERSION -> "Inversión"
    AccountType.TARJETA -> "Tarjeta"
    AccountType.OTRA -> "Otra"
}