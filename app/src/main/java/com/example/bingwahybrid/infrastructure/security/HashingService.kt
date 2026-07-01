package com.example.bingwahybrid.infrastructure.security

import com.example.bingwahybrid.domain.security.HashingService
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class Sha256HashingService @Inject constructor() : HashingService {
    override fun sha256(value: String): String {
        val digest = MessageDigest.getInstance("SHA-256")

        return digest.digest(value.toByteArray())
            .joinToString("") { "%02x".format(it) }
    }
}