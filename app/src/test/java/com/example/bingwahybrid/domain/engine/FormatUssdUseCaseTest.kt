package com.example.bingwahybrid.domain.engine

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
    fun `defaults amount to zero when omitted`() {
        val result = useCase("*544*BH#", phone = "0712345678")

        assertEquals("*544*0712345678#", result)
    }
}
