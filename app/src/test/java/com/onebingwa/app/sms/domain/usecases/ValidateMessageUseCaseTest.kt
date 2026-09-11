package com.onebingwa.app.sms.domain.usecases

import com.onebingwa.app.domain.exception.InvalidSenderException
import com.onebingwa.app.domain.exception.InvalidSubscriptionId
import com.onebingwa.app.sms.domain.model.SmsSender
import com.onebingwa.app.testutil.UseCaseHiltTest
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class ValidateMessageUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: ValidateMessageUseCase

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
    fun `accepts mpesa message`() = runTest {
        useCase(
            message = "You have received Ksh100.00 from John",
            sender = SmsSender.MPESA,
            simSlot = 0,
        )
    }
}
