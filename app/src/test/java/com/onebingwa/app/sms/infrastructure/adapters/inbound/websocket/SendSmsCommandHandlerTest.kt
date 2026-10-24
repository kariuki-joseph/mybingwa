package com.onebingwa.app.sms.infrastructure.adapters.inbound.websocket

import com.onebingwa.app.commandcentre.domain.model.CommandContext
import com.onebingwa.app.commandcentre.domain.model.CommandName
import com.onebingwa.app.sms.application.ports.inbound.SendSms
import com.onebingwa.app.worker.application.ports.outbound.WorkerCredentialPort
import com.onebingwa.app.worker.domain.GroupMemberships
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SendSmsCommandHandlerTest {

    private val sendSms = mockk<SendSms>(relaxed = true)
    private val workerCredentials = mockk<WorkerCredentialPort>()
    private val handler = SendSmsCommandHandler(sendSms, workerCredentials)

    @Test
    fun `handles sms send command`() = runTest {
        val context = context()

        assertTrue(handler.canHandle(context))
        assertFalse(handler.canHandle(context.copy(command = CommandName.reconstitute("send_money"))))
    }

    @Test
    fun `sends sms with normalized phone`() = runTest {
        allowSendMessages()

        handler.handle(context(phone = "+254712345678", message = "Hello"))

        coVerify(exactly = 1) { sendSms("0712345678", "Hello") }
    }

    @Test
    fun `does not send when group lacks send_messages capability`() = runTest {
        every { workerCredentials.memberships() } returns mockk {
            every { canSendMessages() } returns false
        }

        handler.handle(context())

        coVerify(exactly = 0) { sendSms(any(), any(), any(), any()) }
    }

    @Test
    fun `does not send when phone is missing`() = runTest {
        allowSendMessages()

        handler.handle(context(phone = null))

        coVerify(exactly = 0) { sendSms(any(), any(), any(), any()) }
    }

    @Test
    fun `does not send when phone is invalid`() = runTest {
        allowSendMessages()

        handler.handle(context(phone = "not-a-phone"))

        coVerify(exactly = 0) { sendSms(any(), any(), any(), any()) }
    }

    @Test
    fun `does not send when message is missing`() = runTest {
        allowSendMessages()

        handler.handle(context(message = null))

        coVerify(exactly = 0) { sendSms(any(), any(), any(), any()) }
    }

    private fun allowSendMessages() {
        every { workerCredentials.memberships() } returns GroupMemberships.empty()
    }

    private fun context(
        command: String = "sms.send",
        phone: String? = "0712345678",
        message: String? = "Hello",
    ): CommandContext {
        val payload = buildMap<String, Any?> {
            if (phone != null) put("phone", phone)
            if (message != null) put("message", message)
        }
        return CommandContext(
            command = CommandName.reconstitute(command),
            payload = payload,
        )
    }
}
