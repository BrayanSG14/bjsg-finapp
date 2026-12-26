package com.sowel.misfinanzas.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
enum class WorkspaceType { PERSONAL, NEGOCIO }

@Serializable
@Entity(tableName = "workspaces")
data class WorkspaceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: WorkspaceType,
    val colorHex: String,
    val icon: String,
    val createdAt: Long
)