package com.sowel.misfinanzas.data.repository

import com.sowel.misfinanzas.data.local.dao.WorkspaceDao
import com.sowel.misfinanzas.data.local.entity.WorkspaceEntity
import kotlinx.coroutines.flow.Flow

class WorkspaceRepository(private val dao: WorkspaceDao) {
    fun getAllWorkspaces(): Flow<List<WorkspaceEntity>> = dao.getAllWorkspaces()
    suspend fun insert(workspace: WorkspaceEntity): Long = dao.insert(workspace)
}