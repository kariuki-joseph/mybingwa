package com.onebingwa.app.centrifugo.infrastructure.adapter

import com.onebingwa.app.centrifugo.domain.model.CentrifugoChannel
import com.onebingwa.app.centrifugo.application.ports.outbound.TokenPort
import com.onebingwa.app.centrifugo.infrastructure.UserFacingErrors
import com.onebingwa.app.data.local.preferences.SecurePreferencesManager
import com.onebingwa.app.data.remote.api.mapper.toApiError
import com.onebingwa.app.messaging.infrastructure.centrifugo.requests.MessagingTokenRequest
import com.onebingwa.app.data.remote.api.ApiService
import com.onebingwa.app.worker.application.ports.outbound.WorkerCredentialPort
import kotlinx.coroutines.withTimeout
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ApiTokenAdapter @Inject constructor(
    private val apiService: ApiService,
    private val prefsManager: SecurePreferencesManager,
    private val workerCredentials: WorkerCredentialPort,
) : TokenPort {

    override suspend fun fetchConnectionToken(channels: List<String>): String {
        if (!workerCredentials.hasWorkerCredential()) {
            throw Exception("Scan a group QR to join this device")
        }
        val token = withTimeout(TOKEN_FETCH_TIMEOUT_MS) {
            val normalizedChannels = channels
                .map(CentrifugoChannel::normalize)
                .filter { it.isNotEmpty() }
                .distinct()
            val request = MessagingTokenRequest(
                channels = normalizedChannels.takeIf { it.isNotEmpty() },
            )
            val response = apiService.getWorkerCentrifugoConnectionToken(request)
            if (!response.isSuccessful) {
                val apiMessage = response.errorBody()?.toApiError()?.message
                throw Exception(
                    UserFacingErrors.of(apiMessage, "Could not get a realtime token. Please try again."),
                )
            }
            response.body()?.token?.takeIf { it.isNotBlank() }
                ?: throw Exception("Could not get a realtime token. Please try again.")
        }
        prefsManager.putString(KEY_CENTRIFUGO_TOKEN, token)
        return token
    }

    override suspend fun getStoredConnectionToken(): String? {
        return prefsManager.getString(KEY_CENTRIFUGO_TOKEN)?.takeIf { it.isNotBlank() }
    }

    override suspend fun clearConnectionToken() {
        prefsManager.remove(KEY_CENTRIFUGO_TOKEN)
    }

    companion object {
        private const val KEY_CENTRIFUGO_TOKEN = "centrifugo_connection_token"
        private const val TOKEN_FETCH_TIMEOUT_MS = 15_000L
    }
}
