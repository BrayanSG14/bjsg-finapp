package com.sowel.misfinanzas.domain

import com.sowel.misfinanzas.data.local.entity.AccountWithBalance
import com.sowel.misfinanzas.data.local.entity.PlanEntity
import com.sowel.misfinanzas.data.local.entity.PlanType
import com.sowel.misfinanzas.data.local.entity.Recurrence
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.roundToLong

/** A dónde lleva un consejo. */
enum class HealthAction { PLANS, MOVEMENTS, ADD_MOVEMENT, ACCOUNTS }

/** Una observación con las cifras que la sustentan. La pantalla decide cómo se redacta. */
sealed class HealthTip(val action: HealthAction) {
    /** Falta un mes completo con ingresos; las cifras son las del mes en curso. */
    data class NotEnoughData(val incomeCents: Long, val expenseCents: Long) : HealthTip(HealthAction.ADD_MOVEMENT)

    data class Overspending(val monthlyExcessCents: Long) : HealthTip(HealthAction.MOVEMENTS)

    data class LowSavings(val rate: Double, val target: Double, val monthlyMissingCents: Long) :
        HealthTip(HealthAction.MOVEMENTS)

    data class ShortEmergencyFund(val months: Double, val targetMonths: Int, val missingCents: Long) :
        HealthTip(HealthAction.ACCOUNTS)

    data class HighFixedLoad(val ratio: Double, val monthlyCents: Long) : HealthTip(HealthAction.PLANS)

    data object NoRecurringPlans : HealthTip(HealthAction.PLANS)

    data class HighDebt(val debtCents: Long, val ratio: Double) : HealthTip(HealthAction.ACCOUNTS)

    data class OnTrack(val savingsRate: Double) : HealthTip(HealthAction.MOVEMENTS)
}

enum class HealthStatus { GOOD, FAIR, POOR }

/** Cada métrica es null cuando no hay datos suficientes para calcularla. */
data class FinancialHealth(
    val savingsRate: Double?,
    val emergencyFundMonths: Double?,
    val fixedLoad: Double?,
    val debtRatio: Double?,
    /** Meses completos con movimientos que entran en los promedios. */
    val monthsAnalyzed: Int,
    val tips: List<HealthTip>
) {
    // Cada meta cumplida o no; null sin datos. Es lo mismo que se ve en cada métrica.
    val meetsSavings: Boolean? get() = savingsRate?.let { it >= FinancialHealthCalculator.TARGET_SAVINGS }
    val meetsEmergencyFund: Boolean?
        get() = emergencyFundMonths?.let { it >= FinancialHealthCalculator.MIN_EMERGENCY_MONTHS }
    val meetsFixedLoad: Boolean? get() = fixedLoad?.let { it <= FinancialHealthCalculator.MAX_FIXED_LOAD }
    val meetsDebt: Boolean? get() = debtRatio?.let { it <= FinancialHealthCalculator.MAX_DEBT_RATIO }

    /**
     * Bien solo si se cumplen todas las metas que se pueden medir; regular con al menos la mitad.
     * null sin un mes completo con ingresos.
     */
    val status: HealthStatus?
        get() {
            if (savingsRate == null) return null
            val goals = listOfNotNull(meetsSavings, meetsEmergencyFund, meetsFixedLoad, meetsDebt)
            val met = goals.count { it }
            return when {
                met == goals.size -> HealthStatus.GOOD
                met * 2 >= goals.size -> HealthStatus.FAIR
                else -> HealthStatus.POOR
            }
        }
}

object FinancialHealthCalculator {

    // Metas de cada métrica. Fuera de ellas aparece un consejo.
    const val TARGET_SAVINGS = 0.20
    const val MIN_EMERGENCY_MONTHS = 3.0
    const val MAX_FIXED_LOAD = 0.50
    const val MAX_DEBT_RATIO = 0.30

    /**
     * [history] son los meses anteriores al actual: el mes en curso está a medias y distorsionaría
     * los promedios. Los meses sin ningún movimiento no se promedian.
     */
    fun calculate(
        accounts: List<AccountWithBalance>,
        history: List<MonthlySummary>,
        currentMonth: MonthlySummary,
        plans: List<PlanEntity>,
        today: LocalDate,
        zone: ZoneId = ZoneId.systemDefault()
    ): FinancialHealth {
        val months = history.filter { it.hasActivity }
        val totalIncome = months.sumOf { it.incomeCents }
        val totalExpense = months.sumOf { it.expenseCents }
        val avgIncome = if (months.isEmpty()) 0.0 else totalIncome.toDouble() / months.size
        val avgExpense = if (months.isEmpty()) 0.0 else totalExpense.toDouble() / months.size

        val liquid = liquidBalanceCents(accounts).coerceAtLeast(0L)
        val debt = -accounts.filter { it.type.isDebt && it.balanceCents < 0 }
            .sumOf { it.balanceCents }
        val recurring = plans.filter { plan ->
            plan.isActive && plan.type == PlanType.GASTO && plan.recurrence != Recurrence.UNICA &&
                    plan.endDate?.let { !dueDateOf(it, zone).isBefore(today) } != false
        }
        val monthlyFixed = recurring.sumOf { it.amountCents * it.recurrence.timesPerMonth() }

        val savingsRate = if (totalIncome > 0) (totalIncome - totalExpense).toDouble() / totalIncome else null
        val emergencyMonths = if (avgExpense > 0) liquid / avgExpense else null
        // Sin planes recurrentes no se sabe cuánto es fijo: un 0 % sería un diez inmerecido.
        val fixedLoad = if (avgIncome > 0 && recurring.isNotEmpty()) monthlyFixed / avgIncome else null
        val debtRatio = if (avgIncome > 0) debt / avgIncome else null

        val tips = mutableListOf<HealthTip>()

        if (savingsRate == null) {
            tips += HealthTip.NotEnoughData(currentMonth.incomeCents, currentMonth.expenseCents)
        } else if (savingsRate < 0) {
            tips += HealthTip.Overspending((avgExpense - avgIncome).roundToLong())
        } else if (savingsRate < TARGET_SAVINGS) {
            val missing = (avgIncome * TARGET_SAVINGS - (avgIncome - avgExpense)).roundToLong()
            tips += HealthTip.LowSavings(savingsRate, TARGET_SAVINGS, missing)
        }

        if (emergencyMonths != null && emergencyMonths < MIN_EMERGENCY_MONTHS) {
            val missing = (avgExpense * MIN_EMERGENCY_MONTHS).roundToLong() - liquid
            tips += HealthTip.ShortEmergencyFund(emergencyMonths, MIN_EMERGENCY_MONTHS.toInt(), missing)
        }

        if (fixedLoad != null && fixedLoad > MAX_FIXED_LOAD) {
            tips += HealthTip.HighFixedLoad(fixedLoad, monthlyFixed.roundToLong())
        } else if (recurring.isEmpty() && savingsRate != null) {
            tips += HealthTip.NoRecurringPlans
        }

        if (debtRatio != null && debtRatio > MAX_DEBT_RATIO) {
            tips += HealthTip.HighDebt(debt, debtRatio)
        }

        if (tips.isEmpty() && savingsRate != null) {
            tips += HealthTip.OnTrack(savingsRate)
        }

        return FinancialHealth(
            savingsRate = savingsRate,
            emergencyFundMonths = emergencyMonths,
            fixedLoad = fixedLoad,
            debtRatio = debtRatio,
            monthsAnalyzed = months.size,
            tips = tips
        )
    }

    private fun Recurrence.timesPerMonth(): Double = when (this) {
        Recurrence.UNICA -> 0.0
        Recurrence.SEMANAL -> 52.0 / 12
        Recurrence.QUINCENAL -> 2.0
        Recurrence.MENSUAL -> 1.0
        Recurrence.ANUAL -> 1.0 / 12
    }
}
