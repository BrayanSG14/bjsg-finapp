package com.sowel.misfinanzas.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
object Dashboard

@Serializable
object Cuentas

@Serializable
object Movimientos

/** Movimientos abierto desde Análisis, ya filtrado. [categoryId] es 0 para "sin categoría". */
@Serializable
data class MovimientosFiltrados(
    val workspaceId: Long,
    val categoryId: Long,
    /** Con formato `yyyy-MM`. */
    val month: String
)

@Serializable
object Planes

@Serializable
data class AddPlan(val workspaceId: Long)

@Serializable
data class EditPlan(val workspaceId: Long, val planId: Long)

@Serializable
object Analisis

@Serializable
data class AddAccount(val workspaceId: Long)

@Serializable
data class AddMovement(
    val workspaceId: Long,
    /** Cuenta ya elegida; 0 si se entra sin una. */
    val accountId: Long = 0
)

@Serializable
data class EditMovement(val workspaceId: Long, val movementId: Long)

@Serializable
data class EditAccount(val workspaceId: Long, val accountId: Long)

@Serializable
object Ajustes

@Serializable
data class AccountDetail(val workspaceId: Long, val accountId: Long)

@Serializable
data class Categorias(val workspaceId: Long)

@Serializable
data class AddCategory(val workspaceId: Long)

@Serializable
data class EditCategory(val workspaceId: Long, val categoryId: Long)
