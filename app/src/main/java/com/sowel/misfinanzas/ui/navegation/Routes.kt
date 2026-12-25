package com.sowel.misfinanzas.ui.navegation

import kotlinx.serialization.Serializable

@Serializable
object Dashboard

@Serializable
object Cuentas

@Serializable
object Movimientos

@Serializable
object Analisis

@Serializable
data class AddAccount(val workspaceId: Long)

@Serializable
data class AddMovement(val workspaceId: Long)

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

@Serializable
data class Rendimientos(val workspaceId: Long)