package com.sowel.misfinanzas

import android.app.UiModeManager
import android.graphics.Color
import android.os.Bundle
import android.os.SystemClock
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.graphics.drawable.toDrawable
import androidx.core.view.WindowCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sowel.misfinanzas.core.AppViewModelProvider
import com.sowel.misfinanzas.data.repository.ThemeMode
import com.sowel.misfinanzas.ui.feature.lock.LockScreen
import com.sowel.misfinanzas.ui.feature.settings.SettingsViewModel
import com.sowel.misfinanzas.ui.navigation.AppNavigation
import com.sowel.misfinanzas.ui.theme.MisFinanzasTheme
import com.sowel.misfinanzas.ui.theme.isDark

class MainActivity : FragmentActivity() {
    private val settingsViewModel: SettingsViewModel by viewModels { AppViewModelProvider.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppRoot(settingsViewModel)
        }
    }

    override fun onStart() {
        super.onStart()
        // Antes de dibujar: al volver tarde no debe verse ni un instante lo de antes.
        settingsViewModel.onAppForegrounded(SystemClock.elapsedRealtime())
    }

    override fun onStop() {
        super.onStop()
        // Rotar recrea la Activity, pero no cuenta como salir de la app.
        if (!isChangingConfigurations) settingsViewModel.onAppBackgrounded(SystemClock.elapsedRealtime())
    }
}

@Composable
private fun AppRoot(settingsViewModel: SettingsViewModel) {
    val biometricLockEnabled by settingsViewModel.biometricLockEnabled.collectAsStateWithLifecycle()
    val savedThemeMode by settingsViewModel.themeMode.collectAsStateWithLifecycle()

    // Sin bloqueo la sesión cuenta como desbloqueada, así activarlo no bloquea de inmediato.
    LaunchedEffect(biometricLockEnabled) {
        if (biometricLockEnabled == false) settingsViewModel.unlock()
    }

    // Conserva la navegación y los resultados pendientes (selector de archivos) al bloquear.
    val appStateHolder = rememberSaveableStateHolder()

    // Hasta conocer el tema solo se ve el fondo de la ventana.
    val themeMode = savedThemeMode ?: return

    ApplyWindowTheme(themeMode)

    MisFinanzasTheme(themeMode = themeMode) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            when {
                // Cargando la preferencia: no se dibuja ningún dato.
                biometricLockEnabled == null -> Unit
                biometricLockEnabled == false || settingsViewModel.isUnlocked ->
                    appStateHolder.SaveableStateProvider("app") { AppNavigation() }
                else -> LockScreen(
                    takeAutoPrompt = settingsViewModel::takeAutoPrompt,
                    onPromptVisibility = settingsViewModel::onPromptVisibility,
                    onUnlocked = { settingsViewModel.unlock() },
                    onDisableLock = {
                        settingsViewModel.setBiometricLockEnabled(false)
                        settingsViewModel.unlock()
                    }
                )
            }
        }
    }
}

/**
 * Lleva el tema a lo que Compose no dibuja. El sistema recuerda el modo de la app, así la ventana de
 * arranque ya sale en blanco o en negro según lo elegido, aunque el teléfono esté en el contrario.
 */
@Composable
private fun ApplyWindowTheme(themeMode: ThemeMode) {
    val activity = LocalContext.current as FragmentActivity
    val dark = themeMode.isDark()

    LaunchedEffect(themeMode) {
        activity.getSystemService(UiModeManager::class.java).setApplicationNightMode(
            when (themeMode) {
                ThemeMode.SYSTEM -> UiModeManager.MODE_NIGHT_AUTO
                ThemeMode.LIGHT -> UiModeManager.MODE_NIGHT_NO
                ThemeMode.DARK -> UiModeManager.MODE_NIGHT_YES
            }
        )
    }
    LaunchedEffect(dark) {
        val window = activity.window
        window.setBackgroundDrawable((if (dark) Color.BLACK else Color.WHITE).toDrawable())
        window.isNavigationBarContrastEnforced = false
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = !dark
            isAppearanceLightNavigationBars = !dark
        }
    }
}
