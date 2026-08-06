package com.onebingwa.app.infrastructure.security.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.onebingwa.app.data.di.WorkerEntryPoint
import com.onebingwa.app.domain.enums.AppState
import com.onebingwa.app.domain.security.exceptions.TokenExpiredException
import com.onebingwa.app.domain.security.exceptions.TokenNotFoundException
import com.onebingwa.app.domain.security.repository.TokenRepository
import com.onebingwa.app.domain.app_lifecycle.interfaces.AppControl
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class TokenExpirationCheckWorker(
    context: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(context, workerParams) {

    private val tokenRepository: TokenRepository
    private val appControl: AppControl

    init {
        val entryPoint = EntryPointAccessors.fromApplication(context, WorkerEntryPoint::class.java)
        tokenRepository = entryPoint.tokenRepository()
        appControl = entryPoint.getAppControl()
    }

    override suspend fun doWork(): Result {
        return withContext(Dispatchers.IO) {
            try {
                tokenRepository.validateAccessToken()
                Result.success()
            } catch (e: TokenExpiredException) {
                val refreshToken = tokenRepository.getRefreshToken()
                
                if (refreshToken.isNullOrBlank()) {
                    appControl.stopApp()
                } else {
                    val currentState = appControl.appState.value
                    if (currentState == AppState.STATE_RUNNING) {
                        appControl.pauseApp()
                    }
                }
                
                Result.success()
            } catch (e: TokenNotFoundException) {
                val refreshToken = tokenRepository.getRefreshToken()
                
                if (refreshToken.isNullOrBlank()) {
                    appControl.stopApp()
                }
                
                Result.success()
            } catch (e: Exception) {
                Result.retry()
            }
        }
    }
}

