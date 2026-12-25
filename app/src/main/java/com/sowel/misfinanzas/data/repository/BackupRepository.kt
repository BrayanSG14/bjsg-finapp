package com.sowel.misfinanzas.data.repository

import android.content.Context
import android.net.Uri
import com.sowel.misfinanzas.data.local.AppDatabase
import com.sowel.misfinanzas.data.local.BackupData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class BackupRepository(private val database: AppDatabase) {
    private val json = Json { prettyPrint = true; ignoreUnknownKeys = true }

    suspend fun exportToUri(context: Context, uri: Uri) = withContext(Dispatchers.IO) {
        val backup = BackupData(
            workspaces = database.workspaceDao().getAllWorkspacesOnce(),
            accounts = database.accountDao().getAllAccountsOnce(),
            categories = database.categoryDao().getAllCategoriesOnce(),
            movements = database.movementDao().getAllMovementsOnce()
        )
        val jsonString = json.encodeToString(backup)
        context.contentResolver.openOutputStream(uri)?.use { output ->
            output.write(jsonString.toByteArray())
        }
    }

    suspend fun importFromUri(context: Context, uri: Uri) = withContext(Dispatchers.IO) {
        val jsonString = context.contentResolver.openInputStream(uri)?.use { input ->
            input.readBytes().toString(Charsets.UTF_8)
        } ?: return@withContext

        val backup = json.decodeFromString<BackupData>(jsonString)

        database.clearAllTables()
        backup.workspaces.forEach { database.workspaceDao().insert(it) }
        backup.categories.forEach { database.categoryDao().insert(it) }
        backup.accounts.forEach { database.accountDao().insert(it) }
        backup.movements.forEach { database.movementDao().insert(it) }
    }
}