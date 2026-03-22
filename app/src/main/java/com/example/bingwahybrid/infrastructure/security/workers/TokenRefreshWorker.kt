package com.example.bingwahybrid.infrastructure.security.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.bingwahybrid.data.di.WorkerEntryPoint
import com.example.bingwahybrid.domain.security.TokenRefreshService
import com.example.bingwahybrid.domain.security.repository.TokenRepository
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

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
                if (tokenRepository.getRefreshToken().isNullOrBlank()) {
                    return@withContext Result.success()
                }

                val success = tokenRefreshService.refreshAccessToken()
                if (success) Result.success() else Result.retry()
            } catch (_: Exception) {
                Result.retry()
            }
        }
    }
}
