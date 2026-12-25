package com.sowel.misfinanzas.data.repository

import com.sowel.misfinanzas.data.local.WorkspaceDao
import com.sowel.misfinanzas.data.local.WorkspaceEntity
import kotlinx.coroutines.flow.Flow

class WorkspaceRepository(private val dao: WorkspaceDao) {
    fun getAllWorkspaces(): Flow<List<WorkspaceEntity>> = dao.getAllWorkspaces()
    fun getWorkspaceById(id: Long): Flow<WorkspaceEntity?> = dao.getWorkspaceById(id)
    suspend fun insert(workspace: WorkspaceEntity): Long = dao.insert(workspace)
    suspend fun update(workspace: WorkspaceEntity) = dao.update(workspace)
    suspend fun delete(workspace: WorkspaceEntity) = dao.delete(workspace)
}