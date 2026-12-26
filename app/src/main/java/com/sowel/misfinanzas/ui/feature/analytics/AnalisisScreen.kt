package com.sowel.misfinanzas.ui.feature.analytics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sowel.misfinanzas.R
import com.sowel.misfinanzas.core.AppViewModelProvider
import com.sowel.misfinanzas.core.money.formatCents
import com.sowel.misfinanzas.core.money.formatPercent
import com.sowel.misfinanzas.domain.HealthAction
import com.sowel.misfinanzas.domain.MonthlySummary
import com.sowel.misfinanzas.ui.components.AppScrollScreen
import com.sowel.misfinanzas.ui.components.MoneyText
import com.sowel.misfinanzas.ui.components.RowChevron
import com.sowel.misfinanzas.ui.components.RowDivider
import com.sowel.misfinanzas.ui.components.SectionHeader
import com.sowel.misfinanzas.ui.components.charts.BarGroup
import com.sowel.misfinanzas.ui.components.charts.MeterBar
import com.sowel.misfinanzas.ui.components.charts.SimpleBarChart
import com.sowel.misfinanzas.ui.theme.Radius
import com.sowel.misfinanzas.ui.theme.finance
import com.sowel.misfinanzas.ui.theme.pressable
import com.sowel.misfinanzas.ui.feature.movements.NO_CATEGORY
import com.sowel.misfinanzas.ui.util.formatSignedCents
import com.sowel.misfinanzas.ui.util.longLabel
import com.sowel.misfinanzas.ui.util.shortLabel
import java.time.YearMonth

@Composable
fun AnalisisScreen(
    workspaceId: Long,
    onCategoryClick: (categoryId: Long, month: YearMonth) -> Unit,
    onHealthAction: (HealthAction) -> Unit
) {
    val viewModel: AnalisisViewModel = viewModel(factory = AppViewModelProvider.Factory)
    LifecycleResumeEffect(workspaceId) {
        viewModel.load(workspaceId)
        onPauseOrDispose {}
    }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    // Justo al cambiar de espacio no se muestran cifras ajenas.
    val state = uiState?.takeIf { it.workspaceId == workspaceId }

    AppScrollScreen(title = stringResource(R.string.nav_analysis)) {
        if (state == null) return@AppScrollScreen
        val month = state.selected

        // La salud es siempre la de hoy: va antes del selector de mes, que no la cambia.
        HealthSection(state.health, onHealthAction)
        RowDivider(Modifier.padding(vertical = 12.dp))

        MonthPicker(
            month = state.month,
            canGoForward = state.canGoForward,
            onMove = { viewModel.moveMonth(it) }
        )
        MonthOverview(month, !state.canGoForward, state.trend, onSelectMonth = viewModel::selectMonth)

        SectionHeader(stringResource(R.string.analysis_categories))
        CategoryBreakdown(state.categories) { category ->
            onCategoryClick(category.categoryId ?: NO_CATEGORY, state.month)
        }
    }
}

@Composable
private fun MonthPicker(month: YearMonth, canGoForward: Boolean, onMove: (Long) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = month.longLabel(),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = { onMove(-1) }) {
            Icon(
                Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                contentDescription = stringResource(R.string.analysis_month_previous)
            )
        }
        IconButton(
            onClick = { onMove(1) },
            enabled = canGoForward,
            modifier = Modifier.offset(x = 14.dp)
        ) {
            Icon(
                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = stringResource(R.string.analysis_month_next)
            )
        }
    }
}

/** El neto del mes y, debajo, sus dos partes: son a la vez la leyenda de la gráfica que sigue. */
@Composable
private fun MonthOverview(
    month: MonthlySummary,
    isCurrent: Boolean,
    trend: List<MonthlySummary>,
    onSelectMonth: (YearMonth) -> Unit
) {
    val incomeColor = MaterialTheme.finance.positive
    // El gasto va en tinta, como en las listas: el rojo se guarda para las alertas.
    val expenseColor = MaterialTheme.colorScheme.onSurface

    Column {
        Text(
            text = stringResource(if (isCurrent) R.string.analysis_net_current else R.string.analysis_net_past),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 12.dp)
        )
        MoneyText(
            amount = formatSignedCents(month.netCents),
            color = if (month.netCents < 0) MaterialTheme.finance.negative else MaterialTheme.colorScheme.onSurface
        )
        Row(
            modifier = Modifier.padding(top = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            SeriesFigure(stringResource(R.string.income), month.incomeCents, incomeColor, Modifier.weight(1f))
            SeriesFigure(stringResource(R.string.expenses), -month.expenseCents, expenseColor, Modifier.weight(1f))
        }
        SimpleBarChart(
            groups = trend.map {
                BarGroup(
                    label = it.month.shortLabel(),
                    description = stringResource(
                        R.string.analysis_month_description,
                        it.month.longLabel(), formatCents(it.incomeCents), formatCents(it.expenseCents)
                    ),
                    valuesCents = listOf(it.incomeCents, it.expenseCents)
                )
            },
            colors = listOf(incomeColor, expenseColor),
            selectedIndex = trend.indexOf(month),
            onSelect = { onSelectMonth(trend[it].month) },
            modifier = Modifier.fillMaxWidth().padding(top = 24.dp).height(184.dp)
        )
    }
}

@Composable
private fun SeriesFigure(label: String, cents: Long, color: Color, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(7.dp).background(color, Radius.pill))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        MoneyText(formatSignedCents(cents), style = MaterialTheme.typography.headlineSmall)
    }
}

@Composable
private fun CategoryBreakdown(categories: List<CategoryTotal>, onClick: (CategoryTotal) -> Unit) {
    if (categories.isEmpty()) {
        Text(
            text = stringResource(R.string.analysis_categories_empty),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        return
    }
    val total = categories.sumOf { it.totalCents }
    val openLabel = stringResource(R.string.analysis_category_open)
    Column {
        categories.forEach { category ->
            val share = if (total > 0) category.totalCents.toDouble() / total else 0.0
            Column(
                Modifier
                    .fillMaxWidth()
                    .pressable(Radius.control, onClickLabel = openLabel) { onClick(category) }
                    .padding(vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = category.name ?: stringResource(R.string.no_category),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f).alignByBaseline()
                    )
                    Text(
                        text = formatPercent(share),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.alignByBaseline()
                    )
                    Text(
                        text = formatCents(category.totalCents),
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        modifier = Modifier.alignByBaseline()
                    )
                    RowChevron()
                }
                MeterBar(share.toFloat())
            }
        }
    }
}
