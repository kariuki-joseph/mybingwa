package com.example.bingwahybrid.domain.services

import com.example.bingwahybrid.domain.model.SmsMessage
import com.example.bingwahybrid.domain.services.interfaces.MessageExtractor
import com.example.bingwahybrid.domain.sitelink.model.SiteLinkMessage
import java.text.SimpleDateFormat
import java.util.Locale

class SiteLinkMessageExtractor : MessageExtractor {
    // Sample Messages:
    // Old: BHSL TI52G4FK0C Confirmed. You have received Ksh10.00 from 0114662464 for 0758826552 on 21/11/22 at 10:30AM. New M-PESA App. Download now from https://safaricom.co.ke/dl
    // New: BHSL QWERTY123 Confirmed. You have received Ksh20.00 from 0758898777 on 20/12/25 at 12:45PM. Keep Selling. Be a Bingwa Sokoni Champion!
    override fun extractDetails(message: String): SmsMessage {
        val mpesaCodePattern = """BHSL\s+([A-Z0-9]+)\s+Confirmed""".toRegex()
        val fromPhonePattern = """from\s+(\d+)""".toRegex()
        val forPhonePattern = """for\s+(\d+)""".toRegex()
        val amountPattern = """Ksh([\d,]+\.\d{2})""".toRegex()
        val dateTimePattern = """on (\d{2}/\d{2}/\d{2}) at (\d{1,2}:\d{2}) (AM|PM)""".toRegex()

        val mpesaCode = mpesaCodePattern.find(message)?.groupValues?.get(1)
            ?: throw Exception("Invalid M-Pesa Code")

        val fromPhoneMatch = fromPhonePattern.find(message)?.groupValues
            ?: throw Exception("Invalid phone number")
        val senderPhone = fromPhoneMatch[1]

        // If "for" phone number exists, use it, otherwise default to "from" phone number
        val recipientPhone = forPhonePattern.find(message)?.groupValues?.get(1) ?: senderPhone

        val amount = amountPattern.find(message)?.groupValues?.get(1)
            ?.replace(",", "")
            ?.toDouble()
            ?.toInt()
            ?: throw Exception("Invalid amount")

        val time = dateTimePattern.find(message)?.let { match ->
            val (date, time, period) = match.destructured
            parseDateTime(date, time, period)
        } ?: System.currentTimeMillis()

        return SiteLinkMessage(
            mpesaCode = mpesaCode,
            senderName = recipientPhone,
            senderPhone = recipientPhone,
            amount = amount,
            message = message,
            time = time
        )
    }

    private fun parseDateTime(date: String, time: String, period: String): Long {
        val formatter = SimpleDateFormat("dd/MM/yy hh:mm a", Locale.getDefault())
        return try {
            formatter.parse("$date $time $period")?.time ?: System.currentTimeMillis()
        } catch (e: Exception) {
            System.currentTimeMillis()
        }
    }
}
