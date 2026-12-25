package com.sowel.misfinanzas.data.local

import kotlinx.serialization.Serializable

@Serializable
data class BackupData(
    val workspaces: List<WorkspaceEntity>,
    val accounts: List<AccountEntity>,
    val categories: List<CategoryEntity>,
    val movements: List<MovementEntity>
)