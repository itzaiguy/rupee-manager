package com.sithum.rupeemanager.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FinanceMathTest {
    @Test fun openingBalanceIsNotIncome() {
        assertEquals(11_000_000L, FinanceMath.availableBalance(11_000_000L, 0L, 0L, 0L))
    }

    @Test fun incomeAndExpensesUpdateAvailableBalance() {
        assertEquals(11_950_000L, FinanceMath.availableBalance(11_000_000L, 1_000_000L, 50_000L, 0L))
    }

    @Test fun savingsAreSeparatedFromSpendableBalance() {
        assertEquals(9_950_000L, FinanceMath.availableBalance(11_000_000L, 0L, 0L, 1_050_000L))
    }

    @Test fun parsesMoneyWithoutFloatingPoint() {
        assertEquals(123_456L, FinanceMath.parseAmountCents("1,234.56"))
        assertEquals(1L, FinanceMath.parseAmountCents("0.01"))
        assertNull(FinanceMath.parseAmountCents("-10"))
        assertNull(FinanceMath.parseAmountCents("not money"))
    }
}
