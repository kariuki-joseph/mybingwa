package com.onebingwa.app.sms.domain.messageextractor

import com.onebingwa.app.sms.domain.model.SmsMessage

interface MessageExtractor {
    fun extractDetails(message: String): SmsMessage
}