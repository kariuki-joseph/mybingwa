package com.example.bingwahybrid.domain.sms.model

data class SmsContext(
    val message: String,
    val sender: String,
    val simSlot: Int,
    val subscriptionId: Int? = null,
    val isReplay: Boolean = true,
)