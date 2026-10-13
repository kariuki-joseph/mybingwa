package com.onebingwa.app.sms.domain.messageextractor

import com.onebingwa.app.sms.domain.model.MpesaMessage
import com.onebingwa.app.sms.domain.model.SmsMessage
import java.text.SimpleDateFormat
import java.util.Locale
import javax.inject.Inject

/** Leftover local parser. Backend ingest owns paybill confirmation extraction. */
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
            extractWithRegex(
                message,
                "received from\\s+(.+?)\\s+[\\d*]+\\.?\\s*Account Number",
                targetGroup
            ) ?: "Unknown"
        return sender.trim()
    }

    private fun extractPhoneNumber(message: String): String {
        val targetGroup = 1
        val raw = extractWithRegex(
            message,
            "Account Number\\s+(.+?)\\s+New Utility",
            targetGroup
        ) ?: return "Unknown"

        val cleaned = raw
            .trim()
            .replace(" ", "")
            .trim()
        return cleaned.takeLast(9).let { "0$it" }
    }

    private fun extractAmount(message: String): Int {
        val raw = extractWithRegex(
            message,
            "Ksh\\s*([\\d,]+(?:\\.\\d{1,2})?)",
            1
        ) ?: return 0

        return raw
            .replace(",", "")
            .toDoubleOrNull()
            ?.toInt()
            ?: 0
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