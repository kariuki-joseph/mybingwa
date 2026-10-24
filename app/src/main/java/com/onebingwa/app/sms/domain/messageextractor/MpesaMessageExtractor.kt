package com.onebingwa.app.sms.domain.messageextractor

import android.util.Log
import com.onebingwa.app.sms.domain.model.MpesaMessage
import com.onebingwa.app.sms.domain.model.SmsMessage
import java.text.SimpleDateFormat
import java.util.Locale
import javax.inject.Inject

/** Leftover local parser. Backend ingest owns M-Pesa personal-receive extraction. */
class MpesaMessageExtractor @Inject constructor() : MessageExtractor {
    override fun extractDetails(message: String): SmsMessage {
        val mpesaCode = extractMpesaCode(message)
        val senderName = extractSenderName(message)
        val phoneNumber = extractPhoneNumber(message)
        val amount = extractAmount(message)
        val time = extractTime(message)
        Log.d(
            "DefaultMessageExtractor",
            "Extracted details: $senderName, $phoneNumber, $amount, $time"
        )
        return MpesaMessage(mpesaCode, senderName, phoneNumber, amount, message, time = time)
    }

    private fun extractMpesaCode(message: String): String {
        val mpesaCode = extractWithRegex(message, """^(\S+)""", 1) ?: throw Exception("Invalid M-Pesa Code")
        return mpesaCode
    }

    private fun extractSenderName(message: String): String {
        val regex = """from\s+(.+?)\s+([0-9*]{10})""".toRegex(
            setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
        )
        val raw = regex.find(message)?.groups?.get(1)?.value ?: return "Unknown"
        return raw.trim().replace(Regex("""\s+"""), " ")
    }

    private fun extractPhoneNumber(message: String): String {
        return extractWithRegex(message, "([0-9*]{10})", 0) ?: ""
    }

    private fun extractAmount(message: String): Int {
        // Adjust the regex to match numbers with optional commas and two decimal places
        val regex = "Ksh([\\d,]+\\.\\d{2})"
        val extractedAmount = extractWithRegex(message, regex, 1)

        return extractedAmount
            ?.replace(",", "")
            ?.toDouble()
            ?.toInt() ?: 0
    }

    private fun extractTime(message: String): Long {
        val time = extractWithRegex(message, "on (\\d{1,2}/\\d{1,2}/\\d{2,4} at \\d{1,2}:\\d{2} [AP]M)", 1)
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