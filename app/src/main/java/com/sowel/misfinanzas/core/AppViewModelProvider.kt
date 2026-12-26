package com.sowel.misfinanzas.core

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.sowel.misfinanzas.AppContainer
import com.sowel.misfinanzas.MisFinanzasApplication
import com.sowel.misfinanzas.ui.feature.accounts.AccountReviewViewModel
import com.sowel.misfinanzas.ui.feature.accounts.AccountViewModel
import com.sowel.misfinanzas.ui.feature.settings.BackupViewModel
import com.sowel.misfinanzas.ui.feature.categories.CategoryViewModel
import com.sowel.misfinanzas.ui.feature.analytics.AnalisisViewModel
import com.sowel.misfinanzas.ui.feature.dashboard.DashboardViewModel
import com.sowel.misfinanzas.ui.feature.movements.MovementViewModel
import com.sowel.misfinanzas.ui.feature.plans.PlanFormViewModel
import com.sowel.misfinanzas.ui.feature.plans.PlansViewModel
import com.sowel.misfinanzas.ui.feature.settings.SettingsViewModel
import com.sowel.misfinanzas.ui.navigation.WorkspaceViewModel

/** Única fábrica de ViewModels de la app. */
object AppViewModelProvider {
    val Factory: ViewModelProvider.Factory = viewModelFactory {
        initializer { AccountViewModel(container().accountRepository) }
        initializer { AccountReviewViewModel(container().accountRepository, container().preferencesRepository) }
        initializer { BackupViewModel(container().backupRepository, container().preferencesRepository) }
        initializer { CategoryViewModel(container().categoryRepository) }
        initializer {
            AnalisisViewModel(
                container().accountRepository, container().movementRepository,
                container().categoryRepository, container().planRepository
            )
        }
        initializer {
            DashboardViewModel(container().accountRepository, container().movementRepository, container().planRepository)
        }
        initializer { MovementViewModel(container().movementRepository, createSavedStateHandle()) }
        initializer {
            PlanFormViewModel(
                container().planRepository, container().accountRepository,
                container().categoryRepository, createSavedStateHandle()
            )
        }
        initializer {
            PlansViewModel(
                container().planRepository, container().movementRepository,
                container().accountRepository, container().categoryRepository
            )
        }
        initializer { SettingsViewModel(container().preferencesRepository) }
        initializer { WorkspaceViewModel(container().workspaceRepository, container().preferencesRepository) }
    }
}

private fun CreationExtras.container(): AppContainer =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as MisFinanzasApplication).container
