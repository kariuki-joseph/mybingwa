package com.onebingwa.app.sms.domain.handler

interface PrioritizedSmsHandler : SmsMessageHandler {
    val priority: Int
}