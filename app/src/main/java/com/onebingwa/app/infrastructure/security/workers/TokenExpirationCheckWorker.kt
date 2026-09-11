package com.onebingwa.app.infrastructure.security.workers

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.onebingwa.app.data.di.WorkerEntryPoint
import com.onebingwa.app.domain.app_lifecycle.interfaces.AppControl
import com.onebingwa.app.domain.enums.AppState
import com.onebingwa.app.domain.security.JwtExpiry
import com.onebingwa.app.domain.security.TokenRefreshService
import com.onebingwa.app.domain.security.exceptions.TokenExpiredException
import com.onebingwa.app.domain.security.exceptions.TokenNotFoundException
import com.onebingwa.app.domain.security.repository.TokenRepository
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Validates the app access JWT. When it is already expired or inside the
 * [JwtExpiry.REFRESH_WINDOW_MS] window, attempts a refresh before pausing the app.
 */
class TokenExpirationCheckWorker(
    context: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(context, workerParams) {

    private val tokenRepository: TokenRepository
    private val tokenRefreshService: TokenRefreshService
    private val appControl: AppControl

    init {
        val entryPoint = EntryPointAccessors.fromApplication(context, WorkerEntryPoint::class.java)
        tokenRepository = entryPoint.tokenRepository()
        tokenRefreshService = entryPoint.tokenRefreshService()
        appControl = entryPoint.getAppControl()
    }

    override suspend fun doWork(): Result {
        return withContext(Dispatchers.IO) {
            try {
                val accessToken = tokenRepository.getAccessToken()
                if (accessToken.isNullOrBlank()) {
                    handleMissingAccessToken()
                    return@withContext Result.success()
                }

                if (JwtExpiry.expiresWithin(accessToken, JwtExpiry.REFRESH_WINDOW_MS)) {
                    Log.i(TAG, "App access JWT within refresh window or expired — attempting refresh")
                    val refreshed = tryRefreshAccessToken()
                    if (!refreshed) {
                        pauseIfRunning()
                    }
                    return@withContext Result.success()
                }

                tokenRepository.validateAccessToken()
                Result.success()
            } catch (e: TokenExpiredException) {
                Log.i(TAG, "App access JWT expired", e)
                if (!tryRefreshAccessToken()) {
                    pauseIfRunning()
                }
                Result.success()
            } catch (e: TokenNotFoundException) {
                handleMissingAccessToken()
                Result.success()
            } catch (_: Exception) {
                Result.retry()
            }
        }
    }

    private suspend fun tryRefreshAccessToken(): Boolean {
        val refreshToken = tokenRepository.getRefreshToken()
        if (refreshToken.isNullOrBlank()) {
            appControl.stopApp()
            return false
        }
        return tokenRefreshService.refreshAccessToken().also { ok ->
            if (!ok) {
                Log.w(TAG, "Failed to refresh app access JWT")
            }
        }
    }

    private suspend fun handleMissingAccessToken() {
        val refreshToken = tokenRepository.getRefreshToken()
        if (refreshToken.isNullOrBlank()) {
            appControl.stopApp()
            return
        }
        if (!tryRefreshAccessToken()) {
            pauseIfRunning()
        }
    }

    private suspend fun pauseIfRunning() {
        appControl.restorePersistedState()
        if (appControl.appState.value == AppState.STATE_RUNNING) {
            appControl.pauseApp()
        }
    }

    companion object {
        private const val TAG = "TokenExpirationCheck"
    }
}
