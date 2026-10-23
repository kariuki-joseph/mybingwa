package com.onebingwa.app.sms.domain.model

data class SmsContext(
    val message: String,
    val sender: String,
    val simSlot: Int,
    val fingerprint: String,
    val subscriptionId: Int? = null,
    val namespace: String? = null,
    val offerId: String? = null,
    val commandId: String? = null,
)
