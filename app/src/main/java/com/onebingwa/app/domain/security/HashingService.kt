package com.onebingwa.app.domain.security

interface HashingService {
    fun sha256(value: String): String
}