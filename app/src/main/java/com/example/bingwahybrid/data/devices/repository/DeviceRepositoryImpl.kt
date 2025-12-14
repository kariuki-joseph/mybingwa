package com.example.bingwahybrid.data.devices.repository

import com.example.bingwahybrid.data.mappers.toApiError
import com.example.bingwahybrid.data.devices.mappers.toDomain
import com.example.bingwahybrid.data.remote.api.ApiService
import com.example.bingwahybrid.domain.devices.model.Device
import com.example.bingwahybrid.domain.devices.repository.DeviceRepository
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.repository.SettingsRepository
import javax.inject.Inject

class DeviceRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
) : DeviceRepository {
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
}