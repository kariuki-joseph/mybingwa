package com.example.bingwahybrid.data.sms.repository

import com.example.bingwahybrid.domain.sms.repository.ReceivedSmsCache
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject

class InMemoryReceivedSmsCache @Inject constructor() : ReceivedSmsCache {
    private val entries = ConcurrentHashMap<String, Long>()

    override suspend fun add(fingerprint: String): Boolean {
        val now = System.currentTimeMillis()
        clearExpired(now)
        return entries.putIfAbsent(fingerprint, now) == null
    }

    override fun clear() {
        entries.clear()
    }

    private fun clearExpired(now: Long) {
        val cutoff = now - CACHE_TTL
        entries.entries.removeIf { (_, addedAt) -> addedAt < cutoff }
    }

    companion object {
        private const val CACHE_TTL = 20 * 60 * 1000L
    }
}
