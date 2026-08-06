package com.onebingwa.app.domain.sms.handler

interface PrioritizedSmsHandler : SmsMessageHandler {
    val priority: Int
}