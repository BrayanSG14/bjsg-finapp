package com.sowel.misfinanzas.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sowel.misfinanzas.MisFinanzasApplication
import com.sowel.misfinanzas.data.local.CategoryType
import com.sowel.misfinanzas.ui.components.GlassCard
import com.sowel.misfinanzas.ui.components.SimpleBarChart
import com.sowel.misfinanzas.ui.util.currentMonthRange
import com.sowel.misfinanzas.ui.util.formatCents
import com.sowel.misfinanzas.ui.util.formatYearMonthShort
import com.sowel.misfinanzas.ui.viewmodel.CategoryViewModel
import com.sowel.misfinanzas.ui.viewmodel.CategoryViewModelFactory
import com.sowel.misfinanzas.ui.viewmodel.FinancialHealthViewModel
import com.sowel.misfinanzas.ui.viewmodel.FinancialHealthViewModelFactory
import com.sowel.misfinanzas.ui.viewmodel.MovementViewModel
import com.sowel.misfinanzas.ui.viewmodel.MovementViewModelFactory
import dev.chrisbanes.haze.HazeState

@Composable
fun AnalisisScreen(workspaceId: Long, hazeState: HazeState, onViewYields: () -> Unit) {
    val context = LocalContext.current
    val app = context.applicationContext as MisFinanzasApplication
    val movementViewModel: MovementViewModel = viewModel(
        factory = MovementViewModelFactory(app.container.movementRepository)
    )
    val categoryViewModel: CategoryViewModel = viewModel(
        factory = CategoryViewModelFactory(app.container.categoryRepository)
    )
    val financialHealthViewModel: FinancialHealthViewModel = viewModel(
        factory = FinancialHealthViewModelFactory(app.container.accountRepository, app.container.movementRepository)
    )

    val (monthStart, monthEnd) = remember { currentMonthRange() }

    val categorySpending by remember(workspaceId) {
        movementViewModel.categorySpending(workspaceId, monthStart, monthEnd)
    }.collectAsStateWithLifecycle(initialValue = emptyList())

    val categories by remember(workspaceId) {
        categoryViewModel.categoriesForWorkspace(workspaceId, CategoryType.GASTO)
    }.collectAsStateWithLifecycle(initialValue = emptyList())

    val health by remember(workspaceId) {
        financialHealthViewModel.healthForWorkspace(workspaceId, monthStart, monthEnd)
    }.collectAsStateWithLifecycle()

    val monthlySpending by remember(workspaceId) {
        movementViewModel.monthlySpending(workspaceId, 6)
    }.collectAsStateWithLifecycle(initialValue = emptyList())

    val categoryNameById = remember(categories) { categories.associate { it.id to it.name } }
    val totalGastado = remember(categorySpending) { categorySpending.sumOf { it.total } }

    val positiveColor = MaterialTheme.colorScheme.secondary
    val negativeColor = MaterialTheme.colorScheme.error
    val goldColor = MaterialTheme.colorScheme.tertiary
    val primaryColor = MaterialTheme.colorScheme.primary
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
    val secondaryTextColor = MaterialTheme.colorScheme.onSurfaceVariant
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = "Análisis", style = MaterialTheme.typography.headlineMedium)

        GlassCard(
            hazeState = hazeState,
            modifier = Modifier.fillMaxWidth().clickable { onViewYields() }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Ver rendimientos y proyección", style = MaterialTheme.typography.titleMedium, color = goldColor)
                Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = secondaryTextColor)
            }
        }

        health?.let { financialHealth ->
            GlassCard(hazeState = hazeState, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(text = "Salud financiera", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = "${financialHealth.score}/100",
                        style = MaterialTheme.typography.displayLarge,
                        color = when {
                            financialHealth.score >= 70 -> positiveColor
                            financialHealth.score >= 40 -> goldColor
                            else -> negativeColor
                        }
                    )
                    financialHealth.tips.forEach { tip ->
                        Text(text = "• $tip", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        GlassCard(hazeState = hazeState, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(text = "Gastado este mes", style = MaterialTheme.typography.bodyMedium)
                Text(text = formatCents(totalGastado), style = MaterialTheme.typography.displayLarge)
            }
        }

        if (monthlySpending.size >= 2) {
            Text(text = "Tendencia (últimos meses)", style = MaterialTheme.typography.headlineMedium)
            GlassCard(hazeState = hazeState, modifier = Modifier.fillMaxWidth()) {
                val ordered = monthlySpending.reversed()
                SimpleBarChart(
                    values = ordered.map { it.total / 100f },
                    labels = ordered.map { formatYearMonthShort(it.yearMonth) },
                    barColor = onSurfaceColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .padding(20.dp)
                )
            }
        }

        if (categorySpending.isEmpty()) {
            GlassCard(hazeState = hazeState, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Aún no hay gastos este mes en este espacio.",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(24.dp)
                )
            }
        } else {
            Text(text = "Por categoría", style = MaterialTheme.typography.headlineMedium)
            GlassCard(hazeState = hazeState, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    categorySpending.forEach { spending ->
                        val categoryName = categoryNameById[spending.categoryId] ?: "Sin categoría"
                        val fraction = if (totalGastado > 0) spending.total.toFloat() / totalGastado.toFloat() else 0f

                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = categoryName, style = MaterialTheme.typography.bodyLarge)
                                Text(text = formatCents(spending.total), style = MaterialTheme.typography.bodyLarge)
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(trackColor)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(fraction)
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(primaryColor)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}