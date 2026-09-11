package com.onebingwa.app.sms.domain.repository

interface ReceivedSmsCache {
    suspend fun add(fingerprint: String): Boolean
    fun clear()
}