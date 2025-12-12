package com.example.bingwahybrid.domain.security

interface TokenRefreshService {
    suspend fun refreshAccessToken(): Boolean
}