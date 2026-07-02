package com.example.bingwahybrid.data.devices.repository

import android.util.Log
import com.example.bingwahybrid.data.mappers.toApiError
import com.example.bingwahybrid.data.devices.mappers.toDomain
import com.example.bingwahybrid.data.devices.requests.UpdateDeviceTokenRequest
import com.example.bingwahybrid.data.local.preferences.SecurePreferencesManager
import com.example.bingwahybrid.data.remote.api.ApiService
import com.example.bingwahybrid.domain.devices.model.Device
import com.example.bingwahybrid.domain.devices.repository.DeviceRepository
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.settings.repository.SettingsRepository
import javax.inject.Inject

private const val TAG = "DeviceRepositoryImpl"

class DeviceRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
    private val securePrefs: SecurePreferencesManager
) : DeviceRepository {
    private companion object {
        const val KEY_FCM_TOKEN = "fcm_token"
    }

    override suspend fun getMyDevices(): List<Device> {
        try {
            val response = apiService.getMyDevices()
            if (!response.isSuccessful) {
                val message =
                    response.errorBody()?.toApiError()?.message ?: "Error fetching devices"
                throw Exception(message)
            }

            return response.body()?.data?.map { it.toDomain() } ?: emptyList()
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }

    override suspend fun updateDeviceToken(connectId: String, token: String) {
        try {
            val request = UpdateDeviceTokenRequest(token = token)
            val response = apiService.updateDeviceToken(connectId, request)
            if (!response.isSuccessful) {
                val message =
                    response.errorBody()?.toApiError()?.message ?: "Error updating device token"
                throw Exception(message)
            }

            // persist key locally
            securePrefs.putString(KEY_FCM_TOKEN, token)

            Log.d(TAG, "Device token updated successfully: ${response.body()?.data}")
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }

    override fun getMyFcmToken(): String? {
        return securePrefs.getString(KEY_FCM_TOKEN)
    }
}