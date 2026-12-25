package com.sowel.misfinanzas.ui.util

import java.text.NumberFormat
import java.util.Locale

fun formatCents(cents: Long): String {
    val pesos = cents / 100.0
    val formatter = NumberFormat.getCurrencyInstance(Locale("es", "MX"))
    return formatter.format(pesos)
}