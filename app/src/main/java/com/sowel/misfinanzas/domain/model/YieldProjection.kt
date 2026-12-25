package com.sowel.misfinanzas.domain.model

import com.sowel.misfinanzas.data.local.AccountEntity
import kotlin.math.pow

data class YieldProjection(
    val weightedAverageRatePercent: Double,
    val totalYieldGeneratingCents: Long,
    val projectionOneYearCents: Long,
    val projectionFiveYearsCents: Long,
    val projectionTenYearsCents: Long
)

object YieldCalculator {
    fun calculate(accounts: List<AccountEntity>): YieldProjection? {
        val yieldAccounts = accounts.filter { it.generatesYield && it.annualYieldRateBasisPoints != null }
        if (yieldAccounts.isEmpty()) return null

        val totalCents = yieldAccounts.sumOf { it.balanceCents }
        if (totalCents <= 0) return null

        val weightedRate = yieldAccounts.sumOf { account ->
            (account.balanceCents.toDouble() / totalCents.toDouble()) * (account.annualYieldRateBasisPoints!!.toDouble() / 100.0)
        }
        val rateDecimal = weightedRate / 100.0

        return YieldProjection(
            weightedAverageRatePercent = weightedRate,
            totalYieldGeneratingCents = totalCents,
            projectionOneYearCents = projectValue(totalCents, rateDecimal, 1),
            projectionFiveYearsCents = projectValue(totalCents, rateDecimal, 5),
            projectionTenYearsCents = projectValue(totalCents, rateDecimal, 10)
        )
    }

    private fun projectValue(principalCents: Long, annualRate: Double, years: Int): Long {
        val factor = (1.0 + annualRate).pow(years)
        return (principalCents * factor).toLong()
    }
}