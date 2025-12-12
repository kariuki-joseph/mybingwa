package com.example.bingwahybrid.infrastructure.security.workers

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.bingwahybrid.data.di.WorkerEntryPoint
import com.example.bingwahybrid.domain.security.exceptions.TokenExpiredException
import com.example.bingwahybrid.domain.security.TokenRefreshService
import com.example.bingwahybrid.domain.security.repository.TokenRepository
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val TAG = "TokenRefreshWorker"

class TokenRefreshWorker(
    context: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(context, workerParams) {

    private val tokenRepository: TokenRepository
    private val tokenRefreshService: TokenRefreshService

    init {
        val entryPoint = EntryPointAccessors.fromApplication(context, WorkerEntryPoint::class.java)
        tokenRepository = entryPoint.tokenRepository()
        tokenRefreshService = entryPoint.tokenRefreshService()
    }

    override suspend fun doWork(): Result {
        return withContext(Dispatchers.IO) {
            try {
                tokenRepository.validateAccessToken()
                Log.d(TAG, "Token is still valid, no refresh needed")
                Result.success()
            } catch (e: TokenExpiredException) {
                Log.i(TAG, "Attempting to refresh expired token")

                val success = tokenRefreshService.refreshAccessToken()
                if (success) {
                    Result.success()
                } else {
                    Result.retry()
                }
            } catch (e: Exception) {
                Log.w(TAG, "Token validation error: ${e.message}")
                Result.success()
            }
        }
    }
}

