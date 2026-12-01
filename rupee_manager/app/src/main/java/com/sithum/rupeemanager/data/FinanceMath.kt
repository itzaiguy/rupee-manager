package com.sithum.rupeemanager.data

import java.math.BigDecimal
import java.math.RoundingMode

/** All stored amounts are integer cents. No floating-point arithmetic is used for balances. */
object FinanceMath {
    fun availableBalance(
        openingBalanceCents: Long,
        incomeCents: Long,
        expenseCents: Long,
        savingsCents: Long
    ): Long = Math.subtractExact(
        Math.subtractExact(Math.addExact(openingBalanceCents, incomeCents), expenseCents),
        savingsCents
    )

    fun parseAmountCents(raw: String): Long? {
        return try {
            val cleaned = raw.trim().replace(",", "").replace(" ", "")
            if (cleaned.isEmpty()) null else {
                val amount = BigDecimal(cleaned)
                if (amount <= BigDecimal.ZERO) null
                else amount.movePointRight(2).setScale(0, RoundingMode.HALF_UP).longValueExact()
            }
        } catch (_: NumberFormatException) {
            null
        } catch (_: ArithmeticException) {
            null
        }
    }
}
