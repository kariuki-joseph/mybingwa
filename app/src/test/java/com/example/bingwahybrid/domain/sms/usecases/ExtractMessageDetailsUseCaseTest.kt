package com.example.bingwahybrid.domain.sms.usecases

import com.example.bingwahybrid.testutil.UseCaseHiltTest
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class ExtractMessageDetailsUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: ExtractMessageDetailsUseCase

    @Test
    fun `extracts mpesa message details`() {
        val message = "You have received Ksh100.00 from John 0712345678 on 1/1/24"

        val result = useCase(message)

        assertEquals(100, result.amount)
        assertTrue(result.message.contains("received Ksh"))
    }

    @Test
    fun `throws for unknown sms type`() {
        val result = runCatching { useCase("Random unrelated message") }

        assertTrue(result.isFailure)
    }
}
