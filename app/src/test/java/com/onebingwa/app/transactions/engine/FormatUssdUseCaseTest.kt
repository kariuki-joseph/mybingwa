package com.onebingwa.app.transactions.engine

import org.junit.Assert.assertEquals
import org.junit.Test

class FormatUssdUseCaseTest {

    private val useCase = FormatUssdUseCase()

    @Test
    fun `replaces phone and amount placeholders`() {
        val result = useCase("*180*5*BH*AMT#", phone = "0712345678", amount = 100)

        assertEquals("*180*5*0712345678*100#", result)
    }

    @Test
    fun `replaces BH4 without corrupting the placeholder`() {
        val result = useCase("*180*BH4*AMT#", phone = "0712345678", amount = 50)

        assertEquals("*180*0712345678*50#", result)
    }

    @Test
    fun `defaults amount to zero when omitted`() {
        val result = useCase("*544*BH#", phone = "0712345678")

        assertEquals("*544*0712345678#", result)
    }
}
