package com.example.bingwahybrid.domain.sms.usecases

import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.exception.InvalidSenderException
import com.example.bingwahybrid.domain.exception.InvalidSubscriptionId
import com.example.bingwahybrid.domain.sms.model.SmsSender
import com.example.bingwahybrid.testutil.TestFakes
import com.example.bingwahybrid.testutil.UseCaseHiltTest
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class ValidateMessageUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: ValidateMessageUseCase

    @Before
    override fun setUpHilt() {
        super.setUpHilt()
        TestFakes.settingsRepository.enableSim1()
        TestFakes.settingsRepository.enableMpesaProcessing()
    }

    @Test
    fun `rejects blank sender`() = runTest {
        val result = runCatching {
            useCase(
                message = "You have received Ksh100.00 from John",
                sender = "",
                simSlot = 0,
            )
        }

        assertTrue(result.exceptionOrNull() is InvalidSenderException)
    }

    @Test
    fun `rejects invalid sim slot`() = runTest {
        val result = runCatching {
            useCase(
                message = "You have received Ksh100.00 from John",
                sender = SmsSender.MPESA,
                simSlot = -1,
            )
        }

        assertTrue(result.exceptionOrNull() is InvalidSubscriptionId)
    }

    @Test
    fun `accepts mpesa message from enabled sim slot`() = runTest {
        useCase(
            message = "You have received Ksh100.00 from John",
            sender = SmsSender.MPESA,
            simSlot = 0,
        )
    }

    @Test
    fun `rejects mpesa message when processing is disabled`() = runTest {
        TestFakes.settingsRepository.set(AppSetting.PROCESS_MPESA_MESSAGES, "false")

        val result = runCatching {
            useCase(
                message = "You have received Ksh100.00 from John",
                sender = SmsSender.MPESA,
                simSlot = 0,
            )
        }

        assertEquals("Not allowed to process M-Pesa messages", result.exceptionOrNull()?.message)
    }
}
