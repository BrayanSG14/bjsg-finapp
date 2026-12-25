package com.sowel.misfinanzas.domain.model

import com.sowel.misfinanzas.data.local.AccountEntity

data class FinancialHealth(
    val score: Int,
    val ahorroScore: Int,
    val diversificacionScore: Int,
    val rendimientoScore: Int,
    val tips: List<String>
)

object FinancialHealthCalculator {

    fun calculate(
        accounts: List<AccountEntity>,
        ingresosMesCents: Long,
        gastosMesCents: Long
    ): FinancialHealth {
        val ahorroScore = calculateAhorroScore(ingresosMesCents, gastosMesCents)
        val diversificacionScore = calculateDiversificacionScore(accounts)
        val rendimientoScore = calculateRendimientoScore(accounts)

        val overall = (ahorroScore * 0.45 + diversificacionScore * 0.25 + rendimientoScore * 0.30).toInt()

        return FinancialHealth(
            score = overall.coerceIn(0, 100),
            ahorroScore = ahorroScore,
            diversificacionScore = diversificacionScore,
            rendimientoScore = rendimientoScore,
            tips = buildTips(ahorroScore, diversificacionScore, rendimientoScore, ingresosMesCents)
        )
    }

    private fun calculateAhorroScore(ingresosCents: Long, gastosCents: Long): Int {
        if (ingresosCents <= 0) return 50
        val rate = (ingresosCents - gastosCents).toDouble() / ingresosCents.toDouble()
        return ((rate * 250) + 50).toInt().coerceIn(0, 100)
    }

    private fun calculateDiversificacionScore(accounts: List<AccountEntity>): Int {
        if (accounts.isEmpty()) return 0
        val total = accounts.sumOf { it.balanceCents }
        if (total <= 0) return 0
        val concentration = accounts.maxOf { it.balanceCents }.toDouble() / total.toDouble()
        return ((1 - concentration) * 100).toInt().coerceIn(0, 100)
    }

    private fun calculateRendimientoScore(accounts: List<AccountEntity>): Int {
        val total = accounts.sumOf { it.balanceCents }
        if (total <= 0) return 0
        val weightedYield = accounts
            .filter { it.generatesYield && it.annualYieldRateBasisPoints != null }
            .sumOf { (it.balanceCents.toDouble() / total.toDouble()) * (it.annualYieldRateBasisPoints!!.toDouble() / 100.0) }
        return (weightedYield * 10).toInt().coerceIn(0, 100)
    }

    private fun buildTips(ahorroScore: Int, diversificacionScore: Int, rendimientoScore: Int, ingresosCents: Long): List<String> {
        val tips = mutableListOf<String>()

        if (ingresosCents == 0L) {
            tips.add("Aún no registras ingresos este mes, así que no podemos calcular tu ahorro real.")
        } else if (ahorroScore < 40) {
            tips.add("Este mes estás gastando más de lo recomendable respecto a tus ingresos. Revisa qué categoría pesa más en Análisis.")
        } else if (ahorroScore >= 70) {
            tips.add("Vas muy bien este mes — estás ahorrando una parte saludable de tus ingresos.")
        }

        if (diversificacionScore < 40) {
            tips.add("Tienes la mayoría de tu dinero concentrado en una sola cuenta. Diversificar reduce tu riesgo.")
        }

        if (rendimientoScore < 30) {
            tips.add("Ninguna de tus cuentas está generando un rendimiento notable. Considera mover parte de tu efectivo a una que sí lo haga.")
        }

        if (tips.isEmpty()) tips.add("Tu salud financiera se ve equilibrada este mes. Sigue así.")

        return tips
    }
}