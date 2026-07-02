package com.example.bingwahybrid.infrastructure.accountHealth.workers

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.bingwahybrid.data.di.WorkerEntryPoint
import com.example.bingwahybrid.data.mappers.toApiError
import com.example.bingwahybrid.data.remote.api.ApiService
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.settings.repository.SettingsRepository
import com.example.bingwahybrid.domain.security.repository.TokenRepository
import com.example.bingwahybrid.infrastructure.socket.services.SocketForegroundService
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

private const val TAG = "GenerateConnectIdWorker"

class GenerateConnectIdWorker @Inject constructor(
    @ApplicationContext context: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(context, workerParams) {
    private val apiService: ApiService
    private val settingsRepository: SettingsRepository
    val tokenRepository: TokenRepository

    init {
        val entryPoint = EntryPointAccessors.fromApplication(context, WorkerEntryPoint::class.java)
        apiService = entryPoint.apiService()
        settingsRepository = entryPoint.settingsRepository()
        tokenRepository = entryPoint.tokenRepository()
    }

    override suspend fun doWork(): Result {
        return withContext(Dispatchers.IO) {
            try {
                val connectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)
                if (connectId.isNotEmpty()) {
                    return@withContext Result.success()
                }

                val accessToken = tokenRepository.getAccessToken()
                if (accessToken.isNullOrEmpty()) {
                    return@withContext Result.retry()
                }

                val response = apiService.generateHybridConnectId()
                if (!response.isSuccessful) {
                    val errorMessage = response.errorBody()?.toApiError()?.message
                        ?: "Error generating connect ID"
                    throw Exception(errorMessage)
                }

                val generatedConnectId = response.body()?.data?.connectId
                    ?: throw Exception("Invalid response generating connect ID")

                settingsRepository.saveSetting(AppSetting.APP_CONNECT_ID, generatedConnectId)

                connectToSocketService()
                Result.success()
            } catch (e: Exception) {
                Result.retry()
            }
        }
    }

    private fun connectToSocketService() {
        val intent = Intent(applicationContext, SocketForegroundService::class.java).apply {
            action = SocketForegroundService.ACTION_CONNECT
        }
        
        ContextCompat.startForegroundService(applicationContext, intent)
    }
}