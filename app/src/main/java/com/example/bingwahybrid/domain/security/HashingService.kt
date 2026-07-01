package com.example.bingwahybrid.domain.security

interface HashingService {
    fun sha256(value: String): String
}