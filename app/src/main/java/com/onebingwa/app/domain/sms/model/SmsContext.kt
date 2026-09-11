package com.onebingwa.app.domain.sms.model

data class SmsContext(
    val message: String,
    val sender: String,
    val simSlot: Int,
    val fingerprint: String,
    val subscriptionId: Int? = null,
    val namespace: String? = null,
)