package com.example.bingwahybrid.domain.services

import android.util.Log
import com.example.bingwahybrid.domain.model.MpesaMessage
import com.example.bingwahybrid.domain.model.SmsMessage
import com.example.bingwahybrid.domain.services.interfaces.MessageExtractor

class TillMessageExtractor : MessageExtractor {
    override fun extractDetails(message: String): SmsMessage {
        val senderName = extractSenderName(message)
        val phoneNumber = extractPhoneNumber(message)
        val amount = extractAmount(message)
        return MpesaMessage(senderName, phoneNumber, amount, message)
    }

    private fun extractSenderName(message: String): String {
        val sender = extractWithRegex(message, "from \\d{12} (.+?)\\. New", 0) ?: "Unknown"
        val sender1 = extractWithRegex(message, "from \\d{12} (.+?)\\. New", 1) ?: "Unknown"
        val sender2 = extractWithRegex(message, "from \\d{12} (.+?)\\. New", 2) ?: "Unknown"
        Log.d("Sender", "${sender}, ${sender1}, $sender2 $message")
        return sender
    }

    private fun extractPhoneNumber(message: String): String {
        return extractWithRegex(message, "(\\d{12})", 0) ?: "Unknown"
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


    private fun extractWithRegex(message: String, pattern: String, group: Int): String? {
        val regex = pattern.toRegex()
        return regex.find(message)?.groups?.get(group)?.value
    }
}