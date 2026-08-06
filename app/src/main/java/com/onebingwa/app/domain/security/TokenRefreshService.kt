package com.onebingwa.app.domain.security

interface TokenRefreshService {
    suspend fun refreshAccessToken(): Boolean
}