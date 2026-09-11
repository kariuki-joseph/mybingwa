package com.onebingwa.app.security.domain

interface HashingService {
    fun sha256(value: String): String
}