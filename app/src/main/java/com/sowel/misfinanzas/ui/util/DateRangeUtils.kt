package com.sowel.misfinanzas.ui.util

import java.time.YearMonth
import java.time.ZoneId

fun currentMonthRange(): Pair<Long, Long> {
    val now = YearMonth.now()
    val start = now.atDay(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    val end = now.atEndOfMonth().atTime(23, 59, 59).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    return start to end
}

fun formatYearMonthShort(yearMonth: String): String {
    val parts = yearMonth.split("-")
    if (parts.size != 2) return yearMonth
    val month = parts[1].toIntOrNull() ?: return yearMonth
    val monthNames = listOf("Ene", "Feb", "Mar", "Abr", "May", "Jun", "Jul", "Ago", "Sep", "Oct", "Nov", "Dic")
    return monthNames.getOrElse(month - 1) { yearMonth }
}