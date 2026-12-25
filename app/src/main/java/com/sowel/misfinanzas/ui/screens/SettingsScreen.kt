package com.sowel.misfinanzas.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sowel.misfinanzas.MisFinanzasApplication
import com.sowel.misfinanzas.data.repository.ThemeMode
import com.sowel.misfinanzas.ui.components.GlassCard
import com.sowel.misfinanzas.ui.theme.LocalGlassContentColor
import com.sowel.misfinanzas.ui.theme.LocalGlassSecondaryColor
import com.sowel.misfinanzas.ui.viewmodel.BackupViewModel
import com.sowel.misfinanzas.ui.viewmodel.BackupViewModelFactory
import com.sowel.misfinanzas.ui.viewmodel.SettingsViewModel
import com.sowel.misfinanzas.ui.viewmodel.SettingsViewModelFactory
import dev.chrisbanes.haze.HazeState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(hazeState: HazeState, onManageCategories: () -> Unit) {
    val context = LocalContext.current
    val app = context.applicationContext as MisFinanzasApplication
    val settingsViewModel: SettingsViewModel = viewModel(
        factory = SettingsViewModelFactory(app.container.preferencesRepository)
    )
    val backupViewModel: BackupViewModel = viewModel(
        factory = BackupViewModelFactory(app.container.backupRepository)
    )

    val biometricLockEnabled by settingsViewModel.biometricLockEnabled.collectAsStateWithLifecycle()
    val themeMode by settingsViewModel.themeMode.collectAsStateWithLifecycle()

    val contentColor = LocalGlassContentColor.current
    val secondaryColor = LocalGlassSecondaryColor.current

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            backupViewModel.exportTo(context, uri) { success ->
                val message = if (success) {
                    "Respaldo guardado correctamente"
                } else {
                    "No se pudo guardar el respaldo"
                }
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            backupViewModel.importFrom(context, uri) { success ->
                val message = if (success) {
                    "Datos restaurados correctamente"
                } else {
                    "No se pudo restaurar el respaldo"
                }
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Ajustes",
            style = MaterialTheme.typography.headlineMedium,
            color = contentColor
        )

        GlassCard(hazeState = hazeState, modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Apariencia",
                    style = MaterialTheme.typography.titleMedium,
                    color = contentColor
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = themeMode == ThemeMode.GLASS,
                        onClick = { settingsViewModel.setThemeMode(ThemeMode.GLASS) },
                        label = { Text("Vidrio") }
                    )
                    FilterChip(
                        selected = themeMode == ThemeMode.SYSTEM,
                        onClick = { settingsViewModel.setThemeMode(ThemeMode.SYSTEM) },
                        label = { Text("Sistema") }
                    )
                    FilterChip(
                        selected = themeMode == ThemeMode.LIGHT,
                        onClick = { settingsViewModel.setThemeMode(ThemeMode.LIGHT) },
                        label = { Text("Claro") }
                    )
                    FilterChip(
                        selected = themeMode == ThemeMode.DARK,
                        onClick = { settingsViewModel.setThemeMode(ThemeMode.DARK) },
                        label = { Text("Oscuro") }
                    )
                }
                Text(
                    text = "El modo Vidrio usa la imagen de fondo con refracción en tiempo real. " +
                            "Claro y Oscuro usan superficies planas, más legibles para uso diario.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = secondaryColor
                )
            }
        }

        GlassCard(hazeState = hazeState, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onManageCategories() }
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Categorías",
                        style = MaterialTheme.typography.titleMedium,
                        color = contentColor
                    )
                    Text(
                        text = "Crea, edita o elimina tus categorías",
                        style = MaterialTheme.typography.bodyMedium,
                        color = secondaryColor
                    )
                }
            }
        }

        GlassCard(hazeState = hazeState, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Bloqueo biométrico",
                        style = MaterialTheme.typography.titleMedium,
                        color = contentColor
                    )
                    Text(
                        text = "Pide huella o rostro al abrir la app",
                        style = MaterialTheme.typography.bodyMedium,
                        color = secondaryColor
                    )
                }
                Switch(
                    checked = biometricLockEnabled,
                    onCheckedChange = { settingsViewModel.setBiometricLockEnabled(it) }
                )
            }
        }

        GlassCard(hazeState = hazeState, modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Respaldo de datos",
                    style = MaterialTheme.typography.titleMedium,
                    color = contentColor
                )
                Text(
                    text = "Como todo se guarda solo en tu teléfono, exporta un respaldo de vez " +
                            "en cuando por si cambias de equipo.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = secondaryColor
                )
                Button(
                    onClick = {
                        val timestamp = SimpleDateFormat("yyyy-MM-dd_HHmm", Locale.getDefault())
                            .format(Date())
                        exportLauncher.launch("misfinanzas_backup_$timestamp.json")
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Exportar respaldo")
                }
                OutlinedButton(
                    onClick = { importLauncher.launch(arrayOf("application/json")) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Restaurar desde respaldo")
                }
            }
        }
    }
}