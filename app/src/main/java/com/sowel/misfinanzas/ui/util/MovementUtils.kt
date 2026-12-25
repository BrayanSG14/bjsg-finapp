package com.sowel.misfinanzas.ui.util

import com.sowel.misfinanzas.data.local.MovementType
import com.sowel.misfinanzas.data.local.OnlinePlatform
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun MovementType.label(): String = when (this) {
    MovementType.INGRESO -> "Ingreso"
    MovementType.GASTO -> "Gasto"
    MovementType.TRANSFERENCIA -> "Transferencia"
}

fun OnlinePlatform.label(): String = when (this) {
    OnlinePlatform.MERCADO_LIBRE -> "Mercado Libre"
    OnlinePlatform.AMAZON -> "Amazon"
    OnlinePlatform.ALIEXPRESS -> "AliExpress"
    OnlinePlatform.TIKTOK_SHOP -> "TikTok Shop"
    OnlinePlatform.OTRA -> "Otra"
}

fun formatDateShort(millis: Long): String {
    val formatter = SimpleDateFormat("d MMM yyyy", Locale("es", "MX"))
    return formatter.format(Date(millis))
}