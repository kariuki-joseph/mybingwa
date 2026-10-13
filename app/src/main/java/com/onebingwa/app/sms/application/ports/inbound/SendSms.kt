package com.onebingwa.app.sms.application.ports.inbound

interface SendSms {
    suspend operator fun invoke(
        receiverPhone: String,
        message: String,
        simSlot: Int? = null,
        subscriptionId: Int? = null,
    )
}
