package com.onebingwa.app.sms.application.service

import com.onebingwa.app.sms.application.ports.inbound.SendSms
import com.onebingwa.app.sms.application.ports.outbound.SmsSender
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SendSmsService @Inject constructor(
    private val smsSender: SmsSender,
) : SendSms {
    override suspend fun invoke(
        receiverPhone: String,
        message: String,
        simSlot: Int?,
        subscriptionId: Int?,
    ) {
        smsSender.send(receiverPhone, message, simSlot, subscriptionId)
    }
}
