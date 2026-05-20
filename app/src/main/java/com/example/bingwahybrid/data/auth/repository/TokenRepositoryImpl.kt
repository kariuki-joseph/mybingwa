package com.example.bingwahybrid.data.auth.repository

import android.util.Log
import com.auth0.jwt.JWT
import com.auth0.jwt.exceptions.JWTDecodeException
import com.auth0.jwt.exceptions.TokenExpiredException as JWTTokenExpiredException
import com.auth0.jwt.interfaces.DecodedJWT
import com.example.bingwahybrid.data.local.preferences.EncryptedPreferencesManager
import com.example.bingwahybrid.domain.security.exceptions.TokenExpiredException
import com.example.bingwahybrid.domain.security.exceptions.TokenNotFoundException
import com.example.bingwahybrid.domain.security.repository.TokenRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

class TokenRepositoryImpl @Inject constructor(
    private val prefsManager: EncryptedPreferencesManager
) : TokenRepository {

    companion object {
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
    }

    private val _tokenFlow = MutableStateFlow<String?>(null)
    override val accessTokenFlow: StateFlow<String?> = _tokenFlow.asStateFlow()

    init {
        _tokenFlow.value = prefsManager.getString(KEY_ACCESS_TOKEN)
    }

    override suspend fun saveAccessToken(token: String) {
        prefsManager.putString(KEY_ACCESS_TOKEN, token)
        _tokenFlow.value = token
    }

    override suspend fun getAccessToken(): String? {
        return prefsManager.getString(KEY_ACCESS_TOKEN)
    }

    override suspend fun validateAccessToken() {
        val token = getAccessToken()

        if (token.isNullOrBlank()) {
            throw TokenNotFoundException()
        }

        try {
            val decodedJWT = JWT.decode(token)

            val exp = decodedJWT.expiresAt
                ?: throw TokenNotFoundException("Token missing expiration")

            val currentMs = System.currentTimeMillis()
            val expMs = exp.time

            if (currentMs >= expMs) {
                throw TokenExpiredException()
            }

        } catch (e: JWTDecodeException) {
            throw TokenNotFoundException("Invalid session parameters. Please logout and login again.")
        } catch (e: Exception) {
            throw e
        }
    }

    override suspend fun getRefreshToken(): String? {
        return prefsManager.getString(KEY_REFRESH_TOKEN)
    }

    override suspend fun saveRefreshToken(token: String) {
        prefsManager.putString(KEY_REFRESH_TOKEN, token)
    }

    override suspend fun clearAll() {
        prefsManager.remove(KEY_ACCESS_TOKEN)
        prefsManager.remove(KEY_REFRESH_TOKEN)
    }
}