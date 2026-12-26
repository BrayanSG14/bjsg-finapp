package com.sowel.misfinanzas.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable

@Serializable
enum class AccountType {
    BANCO, EFECTIVO, TARJETA_CREDITO, PRESTAMO, INVERSION, OTRA,

    // Anteriores a la versión 4. Ya no se ofrecen; las cuentas que los conservan se clasifican con
    // un aviso o desde su formulario.
    TARJETA, CREDITO;

    /** Pasivo: su saldo es negativo cuando hay deuda, así que resta del patrimonio. */
    val isDebt: Boolean get() = this == TARJETA_CREDITO || this == PRESTAMO || this == CREDITO

    /** Dinero que se puede usar ya: ni inversiones ni deudas. */
    val isLiquid: Boolean get() = this == BANCO || this == EFECTIVO || this == OTRA || this == TARJETA

    /** Falta decidir qué es en realidad. */
    val isLegacy: Boolean get() = this == TARJETA || this == CREDITO

    companion object {
        /** Los que se pueden elegir, en el orden en que se ofrecen. */
        val selectable: List<AccountType> get() = entries.filterNot { it.isLegacy }
    }
}

@OptIn(ExperimentalSerializationApi::class)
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
    /** Saldo antes del primer movimiento. El saldo actual se calcula, ver [AccountWithBalance]. */
    val openingBalanceCents: Long,
    val generatesYield: Boolean,
    val annualYieldRateBasisPoints: Int? = null,
    val colorHex: String,
    val icon: String,
    val createdAt: Long,
    /** Una cuenta archivada no aparece en listas ni totales, pero conserva sus movimientos. */
    val isArchived: Boolean = false,
    /**
     * Si su saldo cuenta en "Puedes gastar". No aplica a las deudas: la de tarjeta siempre se resta.
     * Los respaldos anteriores a la versión 4 no lo traen y toman el valor de su tipo.
     */
    @EncodeDefault val includeInAvailable: Boolean = type.isLiquid
)

/** Cuenta con su saldo actual: saldo inicial más el efecto de todos sus movimientos. */
data class AccountWithBalance(
    @Embedded val account: AccountEntity,
    val balanceCents: Long
) {
    val id: Long get() = account.id
    val name: String get() = account.name
    val type: AccountType get() = account.type
    val generatesYield: Boolean get() = account.generatesYield
    val annualYieldRateBasisPoints: Int? get() = account.annualYieldRateBasisPoints
}
