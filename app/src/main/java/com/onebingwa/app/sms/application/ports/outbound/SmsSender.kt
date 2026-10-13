package com.onebingwa.app.sms.application.ports.outbound

interface SmsSender {
    suspend fun send(
        receiverPhone: String,
        message: String,
        simSlot: Int? = null,
        subscriptionId: Int? = null,
    )
}
