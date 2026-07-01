package com.example.bingwahybrid.domain.sms.repository

interface ReceivedSmsCache {
    suspend fun add(fingerprint: String): Boolean
    fun clear()
}