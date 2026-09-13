package com.onebingwa.app.centrifugo.domain.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CommandsTest {

    @Test
    fun `acks persisted device commands only`() {
        assertTrue(Commands.requiresDeliveryAck(Commands.SEND_MONEY))
        assertTrue(Commands.requiresDeliveryAck(Commands.PROCESS_TRANSACTION))
        assertTrue(Commands.requiresDeliveryAck(Commands.UPDATE_DEVICE_NAME))
        assertTrue(Commands.requiresDeliveryAck(Commands.AIRTIME_BALANCE))
        assertTrue(Commands.requiresDeliveryAck(Commands.SMS_SEND))
        assertTrue(Commands.requiresDeliveryAck("Send_Money"))
    }

    @Test
    fun `does not ack channel-only publishes`() {
        assertFalse(Commands.requiresDeliveryAck(Commands.USSD_RUN))
        assertFalse(Commands.requiresDeliveryAck(Commands.OFFER_RUN))
        assertFalse(Commands.requiresDeliveryAck(Commands.USSD))
        assertFalse(Commands.requiresDeliveryAck(Commands.OFFERS_SYNC))
        assertFalse(Commands.requiresDeliveryAck(Commands.SUCCESS_PATTERNS_SYNC))
        assertFalse(Commands.requiresDeliveryAck(null))
        assertFalse(Commands.requiresDeliveryAck(" "))
    }

    @Test
    fun `update_device_name acks after apply`() {
        assertTrue(Commands.ackAfterApply(Commands.UPDATE_DEVICE_NAME))
        assertFalse(Commands.ackAfterApply(Commands.SEND_MONEY))
        assertFalse(Commands.ackAfterApply(Commands.USSD_RUN))
    }
}
