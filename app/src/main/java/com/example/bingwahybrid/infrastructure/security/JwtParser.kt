package com.example.bingwahybrid.infrastructure.security

import com.auth0.jwt.JWT
import javax.inject.Inject

class JwtParser @Inject constructor() {
    fun extractGroups(accessToken: String): Set<String> {
        val decoded = JWT.decode(accessToken)
        val claim = decoded.getClaim("groups")
        return try {
            claim.asList(String::class.java)?.toSet() ?: emptySet()
        } catch (_: Exception) {
            emptySet()
        }
    }
}