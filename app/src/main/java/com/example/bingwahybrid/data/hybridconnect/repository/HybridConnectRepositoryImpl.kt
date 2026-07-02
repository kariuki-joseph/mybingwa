package com.example.bingwahybrid.data.hybridconnect.repository

import android.util.Log
import com.example.bingwahybrid.data.mappers.toApiError
import com.example.bingwahybrid.data.remote.api.ApiService
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.hybridconnect.repository.HybridConnectRepository
import com.example.bingwahybrid.domain.settings.repository.SettingsRepository
import javax.inject.Inject

private const val TAG = "HybridConnectRepositoryImpl"

class HybridConnectRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
    private val settingsRepository: SettingsRepository,
) : HybridConnectRepository {
    override suspend fun generateConnectId(): String {
        try {
            val response = apiService.generateHybridConnectId()
            if (!response.isSuccessful) {
                val errorCode = response.code()
                Log.e(TAG, "Error code: $errorCode, Error message: ${response.errorBody()}")
                throw Exception(
                    response.errorBody()?.toApiError()?.message ?: "Error generating connectId"
                )
            }
            val connectId = response.body()?.data?.connectId ?: throw Exception("Generated connect ID is too short or empty. Please try again")
            settingsRepository.saveSetting(AppSetting.APP_CONNECT_ID, connectId)
            return connectId
        } catch (e: Exception) {
            Log.e(TAG, "generateConnectId", e)
            throw e
        }
    }
}