package com.sowel.misfinanzas.ui.feature.settings

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sowel.misfinanzas.data.backup.BackupData
import com.sowel.misfinanzas.data.backup.BackupRepository
import com.sowel.misfinanzas.data.repository.PreferencesRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BackupViewModel(
    private val repository: BackupRepository,
    private val preferences: PreferencesRepository
) : ViewModel() {
    /** 0 si nunca se ha exportado; null mientras carga. */
    val lastBackupAt: StateFlow<Long?> = preferences.lastBackupAt
        .map { it ?: 0L }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** Respaldo ya validado que espera la confirmación del usuario. */
    var pendingRestore by mutableStateOf<BackupData?>(null)
        private set

    fun exportTo(context: Context, uri: Uri, onDone: (Boolean) -> Unit) {
        viewModelScope.launch {
            val exported = succeeds { repository.exportToUri(context, uri) }
            // La fecha solo cuenta si el archivo de verdad se escribió.
            if (exported) preferences.setLastBackupAt(System.currentTimeMillis())
            onDone(exported)
        }
    }

    fun prepareRestore(context: Context, uri: Uri, onError: () -> Unit) {
        viewModelScope.launch {
            if (!succeeds { pendingRestore = repository.readFromUri(context, uri) }) onError()
        }
    }

    fun confirmRestore(onDone: (Boolean) -> Unit) {
        val backup = pendingRestore ?: return
        pendingRestore = null
        viewModelScope.launch {
            onDone(succeeds { repository.restore(backup) })
        }
    }

    fun cancelRestore() {
        pendingRestore = null
    }

    private suspend fun succeeds(block: suspend () -> Unit): Boolean = try {
        block()
        true
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        false
    }
}
