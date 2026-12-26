package com.sowel.misfinanzas.ui.feature.settings

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.biometric.BiometricManager
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.SettingsBackupRestore
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sowel.misfinanzas.R
import com.sowel.misfinanzas.core.AppViewModelProvider
import com.sowel.misfinanzas.core.time.daysSince
import com.sowel.misfinanzas.ui.components.AppRow
import com.sowel.misfinanzas.ui.components.AppScrollScreen
import com.sowel.misfinanzas.ui.components.AppSwitch
import com.sowel.misfinanzas.ui.components.RowChevron
import com.sowel.misfinanzas.ui.components.RowDivider
import com.sowel.misfinanzas.ui.components.SectionHeader
import com.sowel.misfinanzas.ui.components.glass.ConfirmSheet
import com.sowel.misfinanzas.ui.util.biometricStatus
import com.sowel.misfinanzas.ui.util.showBiometricPrompt
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Sangría de las líneas entre filas con icono: empiezan donde empieza el texto. */
private val DividerInset = 36.dp

@Composable
fun SettingsScreen(
    onManageCategories: () -> Unit,
    onDataRestored: () -> Unit
) {
    val context = LocalContext.current
    val settingsViewModel: SettingsViewModel = viewModel(
        factory = AppViewModelProvider.Factory
    )
    val backupViewModel: BackupViewModel = viewModel(
        factory = AppViewModelProvider.Factory
    )

    val biometricLockEnabled by settingsViewModel.biometricLockEnabled.collectAsStateWithLifecycle()
    val themeMode by settingsViewModel.themeMode.collectAsStateWithLifecycle()
    val multiSpaceEnabled by settingsViewModel.multiSpaceEnabled.collectAsStateWithLifecycle()

    val lastBackupAt by backupViewModel.lastBackupAt.collectAsStateWithLifecycle()

    fun notify(@StringRes message: Int, duration: Int = Toast.LENGTH_SHORT) {
        Toast.makeText(context, message, duration).show()
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            backupViewModel.exportTo(context, uri) { success ->
                notify(if (success) R.string.settings_export_done else R.string.settings_export_failed)
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            backupViewModel.prepareRestore(context, uri) {
                notify(R.string.settings_restore_invalid, Toast.LENGTH_LONG)
            }
        }
    }

    val enableLockTitle = stringResource(R.string.settings_lock_enable_title)
    fun changeLock(enable: Boolean) {
        if (!enable) {
            settingsViewModel.setBiometricLockEnabled(false)
        } else if (biometricStatus(context) != BiometricManager.BIOMETRIC_SUCCESS) {
            notify(R.string.settings_lock_unavailable, Toast.LENGTH_LONG)
        } else {
            showBiometricPrompt(
                activity = context as FragmentActivity,
                title = enableLockTitle,
                onSuccess = { settingsViewModel.setBiometricLockEnabled(true) },
                onError = { error ->
                    if (error != null) Toast.makeText(context, error, Toast.LENGTH_LONG).show()
                }
            )
        }
    }

    backupViewModel.pendingRestore?.let { backup ->
        ConfirmSheet(
            title = stringResource(R.string.settings_restore_title),
            text = stringResource(
                R.string.settings_restore_body,
                backup.accounts.size, backup.movements.size, backup.categories.size
            ),
            confirmLabel = stringResource(R.string.action_replace),
            onConfirm = {
                backupViewModel.confirmRestore { success ->
                    if (success) onDataRestored()
                    notify(if (success) R.string.settings_restore_done else R.string.settings_restore_failed)
                }
            },
            onDismiss = { backupViewModel.cancelRestore() }
        )
    }

    AppScrollScreen(title = stringResource(R.string.nav_settings)) {
        SectionHeader(stringResource(R.string.settings_appearance), first = true)
        ThemePicker(
            selected = themeMode,
            onSelect = settingsViewModel::setThemeMode,
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
        )

        SectionHeader(stringResource(R.string.settings_security))
        AppRow(
            title = stringResource(R.string.settings_lock),
            subtitle = stringResource(R.string.settings_lock_detail),
            leading = { SettingIcon(Icons.Outlined.Fingerprint) }
        ) {
            AppSwitch(
                checked = biometricLockEnabled == true,
                enabled = biometricLockEnabled != null,
                onCheckedChange = ::changeLock
            )
        }

        SectionHeader(stringResource(R.string.settings_organization))
        AppRow(
            title = stringResource(R.string.categories_title),
            subtitle = stringResource(R.string.settings_categories_detail),
            leading = { SettingIcon(Icons.Outlined.Category) },
            onClick = onManageCategories
        ) { RowChevron() }
        RowDivider(Modifier.padding(start = DividerInset))
        AppRow(
            title = stringResource(R.string.settings_spaces),
            subtitle = stringResource(R.string.settings_spaces_detail),
            leading = { SettingIcon(Icons.Outlined.Storefront) }
        ) {
            AppSwitch(
                checked = multiSpaceEnabled == true,
                enabled = multiSpaceEnabled != null,
                onCheckedChange = settingsViewModel::setMultiSpaceEnabled
            )
        }

        SectionHeader(stringResource(R.string.settings_backup))
        AppRow(
            title = stringResource(R.string.settings_export),
            subtitle = lastBackupAt?.let { lastBackupLabel(it) },
            leading = { SettingIcon(Icons.Outlined.FileUpload) },
            onClick = {
                val timestamp = SimpleDateFormat("yyyy-MM-dd_HHmm", Locale.getDefault())
                    .format(Date())
                exportLauncher.launch("finanzapp_backup_$timestamp.json")
            }
        ) { RowChevron() }
        RowDivider(Modifier.padding(start = DividerInset))
        AppRow(
            title = stringResource(R.string.settings_restore),
            leading = { SettingIcon(Icons.Outlined.SettingsBackupRestore) },
            onClick = { importLauncher.launch(arrayOf("application/json")) }
        ) { RowChevron() }
        Text(
            text = stringResource(R.string.settings_backup_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
private fun lastBackupLabel(lastBackupAt: Long): String {
    if (lastBackupAt == 0L) return stringResource(R.string.settings_backup_never)
    val days = daysSince(lastBackupAt, System.currentTimeMillis())
    return if (days == 0) stringResource(R.string.settings_backup_today)
    else pluralStringResource(R.plurals.settings_backup_days, days, days)
}

@Composable
private fun SettingIcon(imageVector: ImageVector) {
    Icon(
        imageVector = imageVector,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(22.dp)
    )
}
