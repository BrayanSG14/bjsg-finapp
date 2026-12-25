package com.sowel.misfinanzas.ui.util

import com.sowel.misfinanzas.data.local.MovementEntity
import com.sowel.misfinanzas.data.local.MovementType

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
        val effect = when (movement.type) {
            MovementType.INGRESO -> movement.amountCents
            MovementType.GASTO -> -movement.amountCents
            MovementType.TRANSFERENCIA -> if (movement.accountId == accountId) -movement.amountCents else movement.amountCents
        }
        runningBalance -= effect
    }
    balancesAfterEachMovement.add(runningBalance) // saldo antes del primer movimiento

    return balancesAfterEachMovement.reversed()
}