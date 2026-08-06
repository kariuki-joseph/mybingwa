package com.onebingwa.app.domain.sms.handler

import com.onebingwa.app.domain.sms.model.SmsContext

interface SmsMessageHandler {
    suspend fun canHandle(context: SmsContext): Boolean
    suspend fun handle(context: SmsContext)
}