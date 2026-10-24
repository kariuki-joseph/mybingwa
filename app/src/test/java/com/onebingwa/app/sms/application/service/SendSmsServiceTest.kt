package com.onebingwa.app.sms.application.service

import com.onebingwa.app.sms.application.ports.outbound.SmsSender
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class SendSmsServiceTest {

    private val smsSender = mockk<SmsSender>(relaxed = true)
    private val sendSms = SendSmsService(smsSender)

    @Test
    fun `delegates to sms sender`() = runTest {
        sendSms(
            receiverPhone = "0712345678",
            message = "Hello",
            simSlot = 1,
            subscriptionId = 2,
        )

        coVerify(exactly = 1) {
            smsSender.send(
                receiverPhone = "0712345678",
                message = "Hello",
                simSlot = 1,
                subscriptionId = 2,
            )
        }
    }
}
