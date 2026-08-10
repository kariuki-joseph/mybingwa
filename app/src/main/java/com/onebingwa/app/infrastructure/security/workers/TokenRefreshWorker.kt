package com.onebingwa.app.infrastructure.security.workers

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.onebingwa.app.centrifugo.domain.port.inbound.CentrifugoPort
import com.onebingwa.app.data.di.WorkerEntryPoint
import com.onebingwa.app.domain.security.JwtExpiry
import com.onebingwa.app.domain.security.TokenRefreshService
import com.onebingwa.app.domain.security.repository.TokenRepository
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Keeps auth JWTs fresh and, separately, refreshes the Centrifugo join JWT
 * when either is inside the shared pre-expiry window ([JwtExpiry.REFRESH_WINDOW_MS]).
 */
class TokenRefreshWorker(
    context: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(context, workerParams) {

    private val tokenRepository: TokenRepository
    private val tokenRefreshService: TokenRefreshService
    private val centrifugoPort: CentrifugoPort

    init {
        val entryPoint = EntryPointAccessors.fromApplication(context, WorkerEntryPoint::class.java)
        tokenRepository = entryPoint.tokenRepository()
        tokenRefreshService = entryPoint.tokenRefreshService()
        centrifugoPort = entryPoint.centrifugoPort()
    }

    override suspend fun doWork(): Result {
        return withContext(Dispatchers.IO) {
            try {
                val refreshToken = tokenRepository.getRefreshToken()
                if (refreshToken.isNullOrBlank()) {
                    return@withContext Result.success()
                }

                var appRefreshOk = true
                val accessToken = tokenRepository.getAccessToken()
                if (JwtExpiry.expiresWithin(accessToken, JwtExpiry.REFRESH_WINDOW_MS)) {
                    Log.i(TAG, "App access JWT within refresh window — refreshing")
                    appRefreshOk = tokenRefreshService.refreshAccessToken()
                    if (!appRefreshOk) {
                        Log.w(TAG, "App access JWT refresh failed")
                    }
                } else {
                    Log.d(TAG, "App access JWT still fresh — skip refresh")
                }

                // Centrifugo join token is separate; refresh only when near expiry.
                // Requires a usable app access JWT for the messaging token API.
                if (appRefreshOk || !JwtExpiry.expiresWithin(tokenRepository.getAccessToken())) {
                    try {
                        centrifugoPort.refreshConnectionTokenIfNeeded(JwtExpiry.REFRESH_WINDOW_MS)
                    } catch (e: Exception) {
                        Log.w(TAG, "Centrifugo JWT proactive refresh failed", e)
                        // Do not fail the whole worker solely on Centrifugo refresh;
                        // the SDK token getter remains a fallback.
                    }
                }

                if (appRefreshOk) Result.success() else Result.retry()
            } catch (_: Exception) {
                Result.retry()
            }
        }
    }

    companion object {
        private const val TAG = "TokenRefreshWorker"
    }
}
