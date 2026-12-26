package com.sowel.misfinanzas.ui.util

import android.content.res.Resources
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.sowel.misfinanzas.R
import com.sowel.misfinanzas.core.money.formatCents
import com.sowel.misfinanzas.data.local.entity.CategoryType
import com.sowel.misfinanzas.data.local.entity.MovementType
import com.sowel.misfinanzas.data.local.entity.OnlinePlatform
import com.sowel.misfinanzas.data.local.entity.PlanType
import com.sowel.misfinanzas.data.local.entity.Recurrence
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs

@get:StringRes
val MovementType.labelRes: Int
    get() = when (this) {
        MovementType.INGRESO -> R.string.type_income
        MovementType.GASTO -> R.string.type_expense
        MovementType.TRANSFERENCIA -> R.string.type_transfer
        MovementType.AJUSTE -> R.string.type_adjustment
    }

@get:StringRes
val OnlinePlatform.labelRes: Int
    get() = when (this) {
        OnlinePlatform.MERCADO_LIBRE -> R.string.platform_mercado_libre
        OnlinePlatform.AMAZON -> R.string.platform_amazon
        OnlinePlatform.ALIEXPRESS -> R.string.platform_aliexpress
        OnlinePlatform.TIKTOK_SHOP -> R.string.platform_tiktok_shop
        OnlinePlatform.OTRA -> R.string.platform_other
    }

@Composable
fun MovementType.label(): String = stringResource(labelRes)

@Composable
fun OnlinePlatform.label(): String = stringResource(labelRes)

@Composable
fun PlanType.label(): String = stringResource(
    when (this) {
        PlanType.GASTO -> R.string.type_expense
        PlanType.INGRESO -> R.string.type_to_receive
        PlanType.PAGO_TARJETA -> R.string.type_card_payment
    }
)

@Composable
fun CategoryType.label(): String = stringResource(
    when (this) {
        CategoryType.GASTO -> R.string.type_expense
        CategoryType.INGRESO -> R.string.type_income
    }
)

@Composable
fun Recurrence.label(): String = stringResource(
    when (this) {
        Recurrence.UNICA -> R.string.recurrence_once
        Recurrence.SEMANAL -> R.string.recurrence_weekly
        Recurrence.QUINCENAL -> R.string.recurrence_biweekly
        Recurrence.MENSUAL -> R.string.recurrence_monthly
        Recurrence.ANUAL -> R.string.recurrence_yearly
    }
)

private val SPANISH = Locale("es", "MX")

private fun LocalDate.spanish(pattern: String): String =
    format(DateTimeFormatter.ofPattern(pattern, SPANISH)).replace(".", "")

/** "28 dic 2026". */
fun formatDateShort(millis: Long, zone: ZoneId = ZoneId.systemDefault()): String =
    Instant.ofEpochMilli(millis).atZone(zone).toLocalDate().spanish("d MMM yyyy")

/** "28 dic", con el año solo cuando no es el de [today]. */
private fun LocalDate.dayAndMonth(today: LocalDate): String =
    spanish(if (year == today.year) "d MMM" else "d MMM yyyy")

/** Encabezado de un día en una lista: "Hoy", "Ayer" o "Mié 23 dic". */
fun LocalDate.dayLabel(today: LocalDate, resources: Resources): String = when (this) {
    today -> resources.getString(R.string.date_today)
    today.minusDays(1) -> resources.getString(R.string.date_yesterday)
    else -> spanish("EEE").replaceFirstChar { it.uppercase() } + " " + dayAndMonth(today)
}

/** "Vence hoy", "Vence el 28 dic" o "Venció el 20 dic". */
fun LocalDate.dueLabel(today: LocalDate, resources: Resources): String = when {
    isBefore(today) -> resources.getString(R.string.due_past, dayAndMonth(today))
    this == today -> resources.getString(R.string.due_today)
    this == today.plusDays(1) -> resources.getString(R.string.due_tomorrow)
    else -> resources.getString(R.string.due_on, dayAndMonth(today))
}

/** Importe con su signo siempre escrito: "+$100.00", "−$100.00". El cero va sin signo. */
fun formatSignedCents(cents: Long): String = when {
    cents > 0 -> "+" + formatCents(cents)
    cents < 0 -> "−" + formatCents(abs(cents))
    else -> formatCents(0)
}

/** "Dic". Siempre tres letras: según el sistema, septiembre se abrevia "sep" o "sept". */
fun YearMonth.shortLabel(): String = atDay(1).spanish("LLL").take(3).replaceFirstChar { it.uppercase() }

/** "Diciembre 2026". */
fun YearMonth.longLabel(): String = atDay(1).spanish("LLLL yyyy").replaceFirstChar { it.uppercase() }
