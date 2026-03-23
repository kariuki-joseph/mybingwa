package com.example.bingwahybrid.domain.sms.messageextractor

import com.example.bingwahybrid.domain.sms.model.MpesaMessage
import com.example.bingwahybrid.domain.sms.model.SmsMessage
import java.text.SimpleDateFormat
import java.util.Locale
import javax.inject.Inject

class PayBillMessageExtractor @Inject constructor() : MessageExtractor {
    override fun extractDetails(message: String): SmsMessage {
        val mpesaCode = extractMpesaCode(message)
        val senderName = extractSenderName(message)
        val phoneNumber = extractPhoneNumber(message)
        val amount = extractAmount(message)
        val time = extractTime(message)
        return MpesaMessage(mpesaCode, senderName, phoneNumber, amount, message, time = time)
    }


    private fun extractMpesaCode(message: String): String {
        val targetGroup = 1
        val mpesaCode =
            extractWithRegex(message, """^([A-Z0-9]+)\s+Confirmed\.?""", targetGroup)
                ?: throw Exception("Invalid M-Pesa Code")
        return mpesaCode
    }

    private fun extractSenderName(message: String): String {
        val targetGroup = 1
        val sender =
            extractWithRegex(message, "received from ([A-Za-z ]+)\\s+[0-9*]{9,13}\\.?", targetGroup) ?: "Unknown"
        return sender.trim()
    }

    private fun extractPhoneNumber(message: String): String {
        val targetGroup = 1
        return extractWithRegex(message, "Account Number\\s+([0-9+]{9,13})", targetGroup)?.takeLast(9)
            ?.let { "0$it" } ?: "Unknown"
    }

    private fun extractAmount(message: String): Int {
        val targetGroup = 1
        val extractedAmount =
            extractWithRegex(message, "Ksh\\s*([\\d,]+\\.\\d{2})\\s+received", targetGroup)
        return extractedAmount
            ?.replace(",", "")
            ?.toDouble()
            ?.toInt() ?: 0
    }

    private fun extractTime(message: String): Long {
        val targetGroup = 1
        val time =
            extractWithRegex(
                message,
                "on (\\d{1,2}/\\d{1,2}/\\d{2,4} at \\d{1,2}:\\d{2} [AP]M)",
                targetGroup
            )
        return time?.let { timeString ->
            val formatter = SimpleDateFormat("dd/MM/yy 'at' hh:mm a", Locale.ENGLISH)
            formatter.parse(timeString)?.time ?: 0
        } ?: 0
    }

    private fun extractWithRegex(message: String, pattern: String, group: Int): String? {
        val regex = pattern.toRegex(RegexOption.IGNORE_CASE)
        return regex.find(message)?.groups?.get(group)?.value
    }
}