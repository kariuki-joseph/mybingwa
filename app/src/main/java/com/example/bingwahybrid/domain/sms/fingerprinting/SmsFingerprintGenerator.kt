package com.example.bingwahybrid.domain.sms.fingerprinting

import com.example.bingwahybrid.domain.security.HashingService
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SmsFingerprintGenerator @Inject constructor(
    private val hashingService: HashingService
) {
    fun forMessage(message: String, sender: String, timestamp: Long? = null): String {
        val identity = buildString {
            append(sanitizeSms(message))
            append('|')
            append(sender)
            timestamp?.let {
                append('|')
                append(it)
            }
        }

        return hashingService.sha256(identity)
    }

    private fun sanitizeSms(message: String): String {
        return message.lowercase()
            .replace(Regex("[^a-zA-Z0-9]"), "")
    }
}