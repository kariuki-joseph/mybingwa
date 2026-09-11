package com.onebingwa.app.sms.domain.handler

import com.onebingwa.app.sms.domain.model.SmsContext

interface SmsMessageHandler {
    suspend fun canHandle(context: SmsContext): Boolean
    suspend fun handle(context: SmsContext)
}