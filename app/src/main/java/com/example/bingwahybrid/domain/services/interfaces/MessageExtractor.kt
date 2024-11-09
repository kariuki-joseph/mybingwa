package com.example.bingwahybrid.domain.services.interfaces

import com.example.bingwahybrid.domain.model.SmsMessage

interface MessageExtractor {
    fun extractDetails(message: String): SmsMessage
}