package com.example.bingwahybrid.domain.security.repository

import kotlinx.coroutines.flow.Flow

interface TokenRepository {
    val accessTokenFlow: Flow<String?>
    suspend fun saveAccessToken(token: String)
    suspend fun saveRefreshToken(token: String)
    suspend fun getAccessToken(): String?
    suspend fun getRefreshToken(): String?
    suspend fun validateAccessToken()
    suspend fun clearAll()
}