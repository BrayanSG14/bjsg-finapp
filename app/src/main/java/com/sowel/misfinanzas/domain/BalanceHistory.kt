package com.sowel.misfinanzas.domain

import com.sowel.misfinanzas.data.local.entity.MovementEntity
import com.sowel.misfinanzas.data.local.entity.effectOn

fun calculateBalanceHistory(
    movements: List<MovementEntity>,
    accountId: Long,
    currentBalanceCents: Long
): List<Long> {
    // movements viene ordenado por fecha descendente (más reciente primero)
    var runningBalance = currentBalanceCents
    val balancesAfterEachMovement = mutableListOf<Long>()

    movements.forEach { movement ->
        balancesAfterEachMovement.add(runningBalance)
        runningBalance -= movement.effectOn(accountId)
    }
    balancesAfterEachMovement.add(runningBalance) // saldo antes del primer movimiento

    return balancesAfterEachMovement.reversed()
}