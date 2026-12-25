package com.sowel.misfinanzas.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
enum class AccountType { BANCO, EFECTIVO, INVERSION, TARJETA, OTRA }

@Serializable
@Entity(
    tableName = "accounts",
    foreignKeys = [
        ForeignKey(entity = WorkspaceEntity::class, parentColumns = ["id"], childColumns = ["workspaceId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("workspaceId")]
)
data class AccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val workspaceId: Long,
    val name: String,
    val type: AccountType,
    val balanceCents: Long,
    val generatesYield: Boolean,
    val annualYieldRateBasisPoints: Int? = null,
    val colorHex: String,
    val icon: String,
    val createdAt: Long
)