package com.sowel.misfinanzas.ui.feature.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sowel.misfinanzas.data.repository.PreferencesRepository
import com.sowel.misfinanzas.data.repository.ThemeMode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Cuánto se puede salir de la app sin que vuelva a pedir la huella. */
private const val RELOCK_AFTER_MILLIS = 60_000L

internal fun shouldRelock(backgroundedAt: Long, now: Long): Boolean =
    now - backgroundedAt >= RELOCK_AFTER_MILLIS

class SettingsViewModel(private val repository: PreferencesRepository) : ViewModel() {
    /** null mientras DataStore carga: no se debe mostrar ningún dato todavía. */
    val biometricLockEnabled: StateFlow<Boolean?> = repository.biometricLockEnabled
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    /**
     * Desbloqueo de la sesión actual. Solo lo usa la instancia ligada a la Activity: sobrevive a
     * la rotación, pero no a la muerte del proceso.
     */
    var isUnlocked by mutableStateOf(false)
        private set

    private var backgroundedAt: Long? = null
    private var autoPromptPending = true
    private var isPromptVisible = false

    fun unlock() {
        isUnlocked = true
        isPromptVisible = false
    }

    /** [now] viene de un reloj que no cambia al ajustar la hora del teléfono. */
    fun onAppBackgrounded(now: Long) {
        when {
            isUnlocked -> backgroundedAt = now
            // El PIN del teléfono puede abrir otra pantalla: eso no es irse de la app.
            !isPromptVisible -> autoPromptPending = true
        }
    }

    fun onAppForegrounded(now: Long) {
        val since = backgroundedAt ?: return
        backgroundedAt = null
        if (biometricLockEnabled.value != false && shouldRelock(since, now)) {
            isUnlocked = false
            autoPromptPending = true
        }
    }

    /** true una sola vez por cada apertura con la app bloqueada: la huella se pide sin tocar nada. */
    fun takeAutoPrompt(): Boolean = autoPromptPending.also { autoPromptPending = false }

    fun onPromptVisibility(visible: Boolean) {
        isPromptVisible = visible
    }

    /** null mientras carga: dibujar con un tema provisional haría parpadear la pantalla. */
    val themeMode: StateFlow<ThemeMode?> = repository.themeMode
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val multiSpaceEnabled: StateFlow<Boolean?> = repository.multiSpaceEnabled
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun setMultiSpaceEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setMultiSpaceEnabled(enabled)
        }
    }

    fun setBiometricLockEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setBiometricLockEnabled(enabled)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repository.setThemeMode(mode)
        }
    }
}
