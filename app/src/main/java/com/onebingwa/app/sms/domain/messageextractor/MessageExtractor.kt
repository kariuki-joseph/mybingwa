package com.onebingwa.app.sms.domain.messageextractor

import com.onebingwa.app.sms.domain.model.SmsMessage

/**
 * Leftover on-device parser for local SMS (EngageBot, DefaultSmsProcessor).
 * Payment ingest and routing live on the OneBingwa backend
 * (`IngestPaymentMessage`). Do not treat this as the source of truth.
 */
interface MessageExtractor {
    fun extractDetails(message: String): SmsMessage
}