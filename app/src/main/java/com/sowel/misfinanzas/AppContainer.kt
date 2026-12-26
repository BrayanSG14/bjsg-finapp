package com.sowel.misfinanzas

import android.content.Context
import com.sowel.misfinanzas.data.local.AppDatabase
import com.sowel.misfinanzas.data.repository.AccountRepository
import com.sowel.misfinanzas.data.backup.BackupRepository
import com.sowel.misfinanzas.data.repository.CategoryRepository
import com.sowel.misfinanzas.data.repository.MovementRepository
import com.sowel.misfinanzas.data.repository.PlanRepository
import com.sowel.misfinanzas.data.repository.PreferencesRepository
import com.sowel.misfinanzas.data.repository.WorkspaceRepository

class AppContainer(context: Context) {
    private val database = AppDatabase.getInstance(context)

    val workspaceRepository = WorkspaceRepository(database.workspaceDao())
    val accountRepository = AccountRepository(database)
    val categoryRepository = CategoryRepository(database.categoryDao())
    val movementRepository = MovementRepository(database)
    val planRepository = PlanRepository(database)
    val preferencesRepository = PreferencesRepository(context)
    val backupRepository = BackupRepository(database)
}