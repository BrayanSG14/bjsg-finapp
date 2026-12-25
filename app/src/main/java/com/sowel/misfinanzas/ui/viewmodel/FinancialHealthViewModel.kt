package com.sowel.misfinanzas.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sowel.misfinanzas.data.local.MovementType
import com.sowel.misfinanzas.data.repository.AccountRepository
import com.sowel.misfinanzas.data.repository.MovementRepository
import com.sowel.misfinanzas.domain.model.FinancialHealth
import com.sowel.misfinanzas.domain.model.FinancialHealthCalculator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class FinancialHealthViewModel(
    private val accountRepository: AccountRepository,
    private val movementRepository: MovementRepository
) : ViewModel() {

    fun healthForWorkspace(workspaceId: Long, monthStart: Long, monthEnd: Long): StateFlow<FinancialHealth?> {
        val accountsFlow = accountRepository.getAllAccounts(workspaceId)
        val ingresosFlow = movementRepository.getTotalByType(workspaceId, MovementType.INGRESO, monthStart, monthEnd)
        val gastosFlow = movementRepository.getTotalByType(workspaceId, MovementType.GASTO, monthStart, monthEnd)

        return combine(accountsFlow, ingresosFlow, gastosFlow) { accounts, ingresos, gastos ->
            FinancialHealthCalculator.calculate(
                accounts = accounts,
                ingresosMesCents = ingresos ?: 0L,
                gastosMesCents = gastos ?: 0L
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    }
}

class FinancialHealthViewModelFactory(
    private val accountRepository: AccountRepository,
    private val movementRepository: MovementRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return FinancialHealthViewModel(accountRepository, movementRepository) as T
    }
}