package com.example.bingwahybrid.domain.sms.messageextractor

import com.example.bingwahybrid.domain.sms.model.SmsMessage

interface MessageExtractor {
    fun extractDetails(message: String): SmsMessage
}