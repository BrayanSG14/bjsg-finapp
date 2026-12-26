package com.sowel.misfinanzas.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
enum class MovementType {
    INGRESO, GASTO, TRANSFERENCIA,

    /** Corrección manual del saldo. Lleva signo y no cuenta como ingreso ni como gasto. */
    AJUSTE
}

@Serializable
enum class OnlinePlatform { MERCADO_LIBRE, AMAZON, ALIEXPRESS, TIKTOK_SHOP, OTRA }

@Serializable
@Entity(
    tableName = "movements",
    foreignKeys = [
        ForeignKey(entity = WorkspaceEntity::class, parentColumns = ["id"], childColumns = ["workspaceId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = AccountEntity::class, parentColumns = ["id"], childColumns = ["accountId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = AccountEntity::class, parentColumns = ["id"], childColumns = ["destinationAccountId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = CategoryEntity::class, parentColumns = ["id"], childColumns = ["categoryId"], onDelete = ForeignKey.SET_NULL),
        ForeignKey(entity = PlanEntity::class, parentColumns = ["id"], childColumns = ["planId"], onDelete = ForeignKey.SET_NULL)
    ],
    indices = [
        Index("workspaceId"), Index("accountId"), Index("destinationAccountId"), Index("categoryId"),
        // Evita pagar dos veces el mismo vencimiento de un plan.
        Index(value = ["planId", "planDueDate"], unique = true)
    ]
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
    val note: String? = null,
    val planId: Long? = null,
    val planDueDate: Long? = null
)

/**
 * Cuánto cambia este movimiento el saldo de [accountId].
 * La misma regla está escrita en SQL en `AccountDao` y en `MIGRATION_2_3`.
 */
fun MovementEntity.effectOn(accountId: Long): Long {
    var effect = 0L
    if (this.accountId == accountId) {
        effect += when (type) {
            MovementType.INGRESO, MovementType.AJUSTE -> amountCents
            MovementType.GASTO, MovementType.TRANSFERENCIA -> -amountCents
        }
    }
    if (type == MovementType.TRANSFERENCIA && destinationAccountId == accountId) effect += amountCents
    return effect
}
