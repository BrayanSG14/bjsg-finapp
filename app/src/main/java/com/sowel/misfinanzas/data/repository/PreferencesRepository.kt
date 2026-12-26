package com.sowel.misfinanzas.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

enum class ThemeMode { SYSTEM, LIGHT, DARK }

class PreferencesRepository(private val context: Context) {
    private val biometricLockKey = booleanPreferencesKey("biometric_lock_enabled")
    private val themeModeKey = stringPreferencesKey("theme_mode")
    private val accountTypesNoticeKey = booleanPreferencesKey("account_types_notice_seen")

    private val multiSpaceKey = booleanPreferencesKey("multi_space_enabled")
    private val selectedWorkspaceKey = longPreferencesKey("selected_workspace_id")
    private val lastBackupKey = longPreferencesKey("last_backup_at")

    /** Mostrar los demás espacios (Mi Negocio). Apagado, la app solo enseña el personal. */
    val multiSpaceEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[multiSpaceKey] ?: false
    }

    suspend fun setMultiSpaceEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[multiSpaceKey] = enabled
        }
    }

    /** El último espacio elegido; null si nunca se ha cambiado. */
    val selectedWorkspaceId: Flow<Long?> = context.dataStore.data.map { prefs ->
        prefs[selectedWorkspaceKey]
    }

    suspend fun setSelectedWorkspaceId(id: Long) {
        context.dataStore.edit { prefs ->
            prefs[selectedWorkspaceKey] = id
        }
    }

    /** Cuándo se exportó el último respaldo, en milisegundos; null si nunca. */
    val lastBackupAt: Flow<Long?> = context.dataStore.data.map { prefs ->
        prefs[lastBackupKey]
    }

    suspend fun setLastBackupAt(millis: Long) {
        context.dataStore.edit { prefs ->
            prefs[lastBackupKey] = millis
        }
    }

    /** El aviso para clasificar cuentas antiguas ya se cerró. */
    val accountTypesNoticeSeen: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[accountTypesNoticeKey] ?: false
    }

    suspend fun setAccountTypesNoticeSeen(seen: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[accountTypesNoticeKey] = seen
        }
    }

    val biometricLockEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[biometricLockKey] ?: false
    }

    suspend fun setBiometricLockEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[biometricLockKey] = enabled
        }
    }

    // Un valor que ya no existe (el antiguo modo "GLASS") cuenta como no elegido.
    val themeMode: Flow<ThemeMode> = context.dataStore.data.map { prefs ->
        ThemeMode.entries.find { it.name == prefs[themeModeKey] } ?: ThemeMode.SYSTEM
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { prefs ->
            prefs[themeModeKey] = mode.name
        }
    }
}