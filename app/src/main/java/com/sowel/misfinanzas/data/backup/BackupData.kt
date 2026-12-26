@file:OptIn(ExperimentalSerializationApi::class)

package com.sowel.misfinanzas.data.backup

import com.sowel.misfinanzas.data.local.entity.AccountEntity
import com.sowel.misfinanzas.data.local.entity.AccountType
import com.sowel.misfinanzas.data.local.entity.CategoryEntity
import com.sowel.misfinanzas.data.local.entity.MovementEntity
import com.sowel.misfinanzas.data.local.entity.PlanEntity
import com.sowel.misfinanzas.data.local.entity.WorkspaceEntity
import com.sowel.misfinanzas.data.local.entity.effectOn
import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/** Versión del formato que se exporta. Coincide con la versión del esquema de Room. */
const val BACKUP_SCHEMA_VERSION = 4

@Serializable
data class BackupData(
    val workspaces: List<WorkspaceEntity>,
    val accounts: List<AccountEntity>,
    val categories: List<CategoryEntity>,
    val movements: List<MovementEntity>,
    @EncodeDefault val plans: List<PlanEntity> = emptyList(),
    @EncodeDefault val schemaVersion: Int = BACKUP_SCHEMA_VERSION
)

/** Cuenta de los respaldos v1 y v2, que guardaban el saldo actual en lugar del inicial. */
@Serializable
private data class LegacyAccount(
    val id: Long,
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

@Serializable
private data class LegacyBackupData(
    val workspaces: List<WorkspaceEntity>,
    val accounts: List<LegacyAccount>,
    val categories: List<CategoryEntity>,
    val movements: List<MovementEntity>
)

private val backupJson = Json { ignoreUnknownKeys = true }

/**
 * Lee un respaldo de cualquier versión y lo entrega en el formato actual. Los v1 (sin
 * `schemaVersion`) y v2 se convierten igual que la base de datos en `MIGRATION_2_3`. A un v3 solo
 * le faltan campos que tienen un valor por omisión, como en `MIGRATION_3_4`.
 */
fun decodeBackup(text: String): BackupData {
    val root = backupJson.parseToJsonElement(text).jsonObject
    return when (root["schemaVersion"]?.jsonPrimitive?.int ?: 1) {
        1, 2 -> backupJson.decodeFromJsonElement<LegacyBackupData>(root).toCurrent()
        3 -> backupJson.decodeFromJsonElement<BackupData>(root).copy(schemaVersion = BACKUP_SCHEMA_VERSION)
        // Una versión desconocida la rechaza validate().
        else -> backupJson.decodeFromJsonElement<BackupData>(root)
    }
}

private fun LegacyBackupData.toCurrent() = BackupData(
    workspaces = workspaces,
    accounts = accounts.map { legacy ->
        AccountEntity(
            id = legacy.id,
            workspaceId = legacy.workspaceId,
            name = legacy.name,
            type = legacy.type,
            openingBalanceCents = legacy.balanceCents - movements.sumOf { it.effectOn(legacy.id) },
            generatesYield = legacy.generatesYield,
            annualYieldRateBasisPoints = legacy.annualYieldRateBasisPoints,
            colorHex = legacy.colorHex,
            icon = legacy.icon,
            createdAt = legacy.createdAt
        )
    },
    categories = categories,
    movements = movements
)

/**
 * Comprueba que el respaldo se pueda insertar completo antes de borrar nada.
 *
 * No rechaza montos negativos o en cero: versiones anteriores permitían guardarlos y esos
 * respaldos deben seguir restaurándose.
 *
 * @throws IllegalArgumentException si el respaldo no es válido.
 */
fun BackupData.validate() {
    require(schemaVersion == BACKUP_SCHEMA_VERSION) { "Versión de respaldo no compatible: $schemaVersion" }
    require(workspaces.isNotEmpty()) { "El respaldo no tiene espacios" }

    val workspaceIds = uniqueIds("espacios", workspaces.map { it.id })
    val accountIds = uniqueIds("cuentas", accounts.map { it.id })
    val categoryIds = uniqueIds("categorías", categories.map { it.id })
    val planIds = uniqueIds("planes", plans.map { it.id })
    uniqueIds("movimientos", movements.map { it.id })

    require(accounts.all { it.workspaceId in workspaceIds }) { "Hay cuentas sin espacio" }
    require(categories.all { it.workspaceId in workspaceIds }) { "Hay categorías sin espacio" }
    require(
        plans.all { plan ->
            plan.workspaceId in workspaceIds &&
                    plan.accountId in accountIds &&
                    (plan.destinationAccountId == null || plan.destinationAccountId in accountIds) &&
                    (plan.categoryId == null || plan.categoryId in categoryIds)
        }
    ) { "Hay planes con referencias rotas" }
    require(
        movements.all { movement ->
            movement.workspaceId in workspaceIds &&
                    movement.accountId in accountIds &&
                    (movement.destinationAccountId == null || movement.destinationAccountId in accountIds) &&
                    (movement.categoryId == null || movement.categoryId in categoryIds) &&
                    (movement.planId == null || movement.planId in planIds)
        }
    ) { "Hay movimientos con referencias rotas" }

    val planPayments = movements.filter { it.planId != null && it.planDueDate != null }
        .map { it.planId to it.planDueDate }
    require(planPayments.size == planPayments.toSet().size) { "Hay un vencimiento pagado dos veces" }
}

private fun uniqueIds(table: String, ids: List<Long>): Set<Long> {
    val unique = ids.toSet()
    // Un id 0 haría que Room asigne otro y se romperían las referencias.
    require(unique.size == ids.size && ids.all { it > 0 }) { "Identificadores inválidos en $table" }
    return unique
}
