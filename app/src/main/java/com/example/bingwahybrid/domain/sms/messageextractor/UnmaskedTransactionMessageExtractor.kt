package com.example.bingwahybrid.domain.sms.messageextractor

import com.example.bingwahybrid.domain.sms.model.MpesaMessage
import com.example.bingwahybrid.domain.sms.model.SmsMessage
import javax.inject.Inject

class UnmaskedTransactionMessageExtractor @Inject constructor() : MessageExtractor {
    override fun extractDetails(message: String): SmsMessage {
        val mpesaCode = extractMpesaCode(message)
        val senderName = extractSenderName(message)
        val senderPhone = extractSenderPhone(message)
        return MpesaMessage(
            mpesaCode = mpesaCode,
            senderName = senderName,
            senderPhone = senderPhone,
            amount = 0,
            message = message,
            time = System.currentTimeMillis()
        )
    }


    private fun extractMpesaCode(message: String): String {
        val pattern = "for M-PESA Transaction ID\\s*([A-Z0-9]+) has been approved\\.?"

        return extractWithRegex(message, pattern, 1) ?: throw Exception("Invalid M-Pesa Code")
    }

    private fun extractSenderPhone(message: String): String {
        val pattern = "here are the details ([0-9]+)\\s*-\\s*([A-Za-z0-9 ]+)"
        return extractWithRegex(message, pattern, 1) ?: "Unknown"
    }

    private fun extractSenderName(message: String): String {
        val pattern = "here are the details ([0-9]+)\\s*-\\s*([A-Za-z0-9 ]+)"
        return extractWithRegex(message, pattern, 2) ?: "Unknown"
    }

    private fun extractWithRegex(message: String, pattern: String, group: Int): String? {
        val regex = pattern.toRegex(RegexOption.IGNORE_CASE)
        return regex.find(message)?.groups?.get(group)?.value
    }
}