package com.example.bingwahybrid.infrastructure.security.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.bingwahybrid.data.di.WorkerEntryPoint
import com.example.bingwahybrid.domain.enums.AppState
import com.example.bingwahybrid.domain.security.exceptions.TokenExpiredException
import com.example.bingwahybrid.domain.security.exceptions.TokenNotFoundException
import com.example.bingwahybrid.domain.security.repository.TokenRepository
import com.example.bingwahybrid.domain.app_lifecycle.interfaces.AppControl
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

