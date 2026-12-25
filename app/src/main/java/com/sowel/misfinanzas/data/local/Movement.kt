package com.sowel.misfinanzas.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
enum class MovementType { INGRESO, GASTO, TRANSFERENCIA }

@Serializable
enum class OnlinePlatform { MERCADO_LIBRE, AMAZON, ALIEXPRESS, TIKTOK_SHOP, OTRA }

@Serializable
@Entity(
    tableName = "movements",
    foreignKeys = [
        ForeignKey(entity = WorkspaceEntity::class, parentColumns = ["id"], childColumns = ["workspaceId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = AccountEntity::class, parentColumns = ["id"], childColumns = ["accountId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = AccountEntity::class, parentColumns = ["id"], childColumns = ["destinationAccountId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = CategoryEntity::class, parentColumns = ["id"], childColumns = ["categoryId"], onDelete = ForeignKey.SET_NULL)
    ],
    indices = [Index("workspaceId"), Index("accountId"), Index("destinationAccountId"), Index("categoryId")]
)
data class MovementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val workspaceId: Long,
    val type: MovementType,
    val accountId: Long,
    val destinationAccountId: Long? = null,
    val categoryId: Long? = null,
    val amountCents: Long,
    val date: Long,
    val platform: OnlinePlatform? = null,
    val productName: String? = null,
    val note: String? = null
)