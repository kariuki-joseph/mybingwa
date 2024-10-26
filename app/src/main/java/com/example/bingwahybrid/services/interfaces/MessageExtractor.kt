package com.example.bingwahybrid.services.interfaces

import com.example.bingwahybrid.data.models.SmsMessage

interface MessageExtractor {
    fun extractDetails(message: String): SmsMessage
}