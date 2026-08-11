package com.onebingwa.app.devices.infrastructure.adapter

import com.onebingwa.app.data.mappers.toApiError
import com.onebingwa.app.data.remote.api.ApiService
import com.onebingwa.app.devices.domain.model.Device
import com.onebingwa.app.devices.domain.port.outbound.DeviceRemotePort
import com.onebingwa.app.devices.infrastructure.UserFacingErrors
import com.onebingwa.app.devices.infrastructure.dto.RenameDeviceRequest
import com.onebingwa.app.devices.infrastructure.mapper.toDomain
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ApiDeviceRemoteAdapter @Inject constructor(
    private val apiService: ApiService,
) : DeviceRemotePort {

    override suspend fun claim(): Device {
        val response = apiService.claimDevice()
        if (!response.isSuccessful) {
            val message = UserFacingErrors.of(
                response.errorBody()?.toApiError()?.message,
                "Could not claim a device name. Please try again.",
            )
            throw Exception(message)
        }
        return response.body()?.data?.toDomain()
            ?: throw Exception("Could not claim a device name. Please try again.")
    }

    override suspend fun listMine(offset: Int, limit: Int): List<Device> {
        val response = apiService.listMyDevices(offset = offset, limit = limit)
        if (!response.isSuccessful) {
            val message = UserFacingErrors.of(
                response.errorBody()?.toApiError()?.message,
                "Could not load devices",
            )
            throw Exception(message)
        }
        return response.body()?.data?.map { it.toDomain() }.orEmpty()
    }

    override suspend fun rename(deviceId: String, name: String): Device {
        val response = apiService.renameDevice(
            deviceId = deviceId,
            request = RenameDeviceRequest(name = name.trim()),
        )
        if (!response.isSuccessful) {
            val message = UserFacingErrors.of(
                response.errorBody()?.toApiError()?.message,
                "Could not update device name",
            )
            throw Exception(message)
        }
        return response.body()?.data?.toDomain()
            ?: throw Exception("Could not update device name")
    }

    override suspend fun delete(deviceId: String) {
        val response = apiService.deleteDevice(deviceId)
        if (!response.isSuccessful) {
            val message = UserFacingErrors.of(
                response.errorBody()?.toApiError()?.message,
                "Could not delete device",
            )
            throw Exception(message)
        }
    }
}
