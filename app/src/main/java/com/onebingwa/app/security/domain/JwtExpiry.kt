package com.onebingwa.app.security.domain

import com.auth0.jwt.JWT

object JwtExpiry {
    const val REFRESH_WINDOW_MS = 20L * 60L * 1000L

    fun expiresAtMillis(token: String): Long? {
        return runCatching {
            JWT.decode(token).expiresAt?.time
        }.getOrNull()
    }

    fun expiresWithin(token: String?, windowMs: Long = REFRESH_WINDOW_MS): Boolean {
        if (token.isNullOrBlank()) return true
        val expiresAt = expiresAtMillis(token) ?: return true
        return System.currentTimeMillis() >= (expiresAt - windowMs)
    }
}
