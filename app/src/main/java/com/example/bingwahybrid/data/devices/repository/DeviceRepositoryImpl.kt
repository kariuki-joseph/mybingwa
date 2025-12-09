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
    private val settingsRepository: SettingsRepository,
    private val apiService: ApiService,
) : DeviceRepository {
    override suspend fun getAgentDevices(): List<Device> {
        try {
            val agentId = settingsRepository.getSetting(AppSetting.AGENT_ID);
            val response = apiService.getAgentDevices(agentId)
            if (!response.isSuccessful) {
                val message = response.errorBody().toApiError()?.message ?: "Unknown error"
                throw Exception(message)
            }
            val devicesResponse = response.body() ?: throw Exception("Empty response body")
            return devicesResponse.data?.map { it.toDomain() } ?: emptyList()
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }
}