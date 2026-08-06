package com.onebingwa.app.domain.sms.messageextractor

import com.onebingwa.app.domain.sms.model.SmsMessage

interface MessageExtractor {
    fun extractDetails(message: String): SmsMessage
}