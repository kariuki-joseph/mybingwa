package com.example.bingwahybrid.domain.model

data class MpesaMessage(
    override val senderName: String,
    override val senderPhone: String,
    override val amount: Int,
    override val message: String,
    override val time: Long = System.currentTimeMillis(),
): SmsMessage