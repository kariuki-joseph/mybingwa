package com.example.bingwahybrid.domain.sms.model

data class RawSmsMessage(
    val message: String,
    val sender: String,
    val simSlot: Int,
    val timestamp: Long
)