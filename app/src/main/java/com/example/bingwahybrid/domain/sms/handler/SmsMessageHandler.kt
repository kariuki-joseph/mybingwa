package com.example.bingwahybrid.domain.sms.handler

import com.example.bingwahybrid.domain.sms.model.SmsContext

interface SmsMessageHandler {
    suspend fun canHandle(context: SmsContext): Boolean
    suspend fun handle(context: SmsContext)
}