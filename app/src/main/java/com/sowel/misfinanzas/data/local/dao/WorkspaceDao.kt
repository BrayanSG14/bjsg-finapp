package com.sowel.misfinanzas.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import com.sowel.misfinanzas.data.local.entity.WorkspaceEntity

@Dao
interface WorkspaceDao {
    @Query("SELECT * FROM workspaces ORDER BY createdAt ASC")
    fun getAllWorkspaces(): Flow<List<WorkspaceEntity>>

    @Query("SELECT * FROM workspaces")
    suspend fun getAllWorkspacesOnce(): List<WorkspaceEntity>

    @Query("DELETE FROM workspaces")
    suspend fun deleteAll()

    @Insert
    suspend fun insert(workspace: WorkspaceEntity): Long
}