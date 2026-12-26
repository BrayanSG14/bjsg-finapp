package com.sowel.misfinanzas.data.backup

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.sowel.misfinanzas.data.local.AppDatabase
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class BackupRepository(private val database: AppDatabase) {
    private val json = Json { prettyPrint = true }

    suspend fun exportToUri(context: Context, uri: Uri) = withContext(Dispatchers.IO) {
        // Una sola transacción para que las cinco tablas correspondan al mismo instante.
        val backup = database.withTransaction {
            BackupData(
                workspaces = database.workspaceDao().getAllWorkspacesOnce(),
                accounts = database.accountDao().getAllAccountsOnce(),
                categories = database.categoryDao().getAllCategoriesOnce(),
                movements = database.movementDao().getAllMovementsOnce(),
                plans = database.planDao().getAllPlansOnce(),
                schemaVersion = BACKUP_SCHEMA_VERSION
            )
        }
        val jsonString = json.encodeToString(backup)
        val output = context.contentResolver.openOutputStream(uri)
            ?: throw IOException("No se pudo abrir el archivo para escribir")
        output.use { it.write(jsonString.toByteArray()) }
    }

    /** Lee y valida un respaldo sin tocar la base de datos. */
    suspend fun readFromUri(context: Context, uri: Uri): BackupData = withContext(Dispatchers.IO) {
        val input = context.contentResolver.openInputStream(uri)
            ?: throw IOException("No se pudo abrir el respaldo")
        val jsonString = input.use { it.readBytes().toString(Charsets.UTF_8) }

        decodeBackup(jsonString).also { it.validate() }
    }

    /** Reemplaza todos los datos. Si algo falla, la transacción deja los datos anteriores. */
    suspend fun restore(backup: BackupData) {
        backup.validate()
        database.withTransaction {
            database.movementDao().deleteAll()
            database.planDao().deleteAll()
            database.accountDao().deleteAll()
            database.categoryDao().deleteAll()
            database.workspaceDao().deleteAll()

            backup.workspaces.forEach { database.workspaceDao().insert(it) }
            backup.categories.forEach { database.categoryDao().insert(it) }
            backup.accounts.forEach { database.accountDao().insert(it) }
            backup.plans.forEach { database.planDao().insert(it) }
            backup.movements.forEach { database.movementDao().insert(it) }
        }
    }
}
