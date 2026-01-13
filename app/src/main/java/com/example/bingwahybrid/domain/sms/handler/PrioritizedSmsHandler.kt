package com.example.bingwahybrid.domain.sms.handler

interface PrioritizedSmsHandler : SmsMessageHandler {
    val priority: Int
}