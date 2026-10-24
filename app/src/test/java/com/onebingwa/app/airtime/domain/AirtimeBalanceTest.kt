package com.onebingwa.app.airtime.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class AirtimeBalanceTest {

    @Test
    fun `parseAmount extracts the first number`() {
        assertEquals(12.5, AirtimeBalance.parseAmount("Airtime Bal: 12.50KSH"), 0.0)
        assertEquals(5.0, AirtimeBalance.parseAmount("5.00"), 0.0)
        assertEquals(8.25, AirtimeBalance.parseAmount("Airtime 8.25"), 0.0)
    }

    @Test
    fun `parseAmount returns zero when no number is present`() {
        assertEquals(0.0, AirtimeBalance.parseAmount(""), 0.0)
        assertEquals(0.0, AirtimeBalance.parseAmount("no balance"), 0.0)
    }
}
