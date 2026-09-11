package com.onebingwa.app.devices.infrastructure.adapter

import com.onebingwa.app.data.remote.api.mapper.toApiError
import com.onebingwa.app.data.remote.api.ApiService
import com.onebingwa.app.devices.domain.model.Device
import com.onebingwa.app.devices.domain.model.DeviceId
import com.onebingwa.app.devices.domain.port.outbound.DeviceRemotePort
import com.onebingwa.app.devices.infrastructure.UserFacingErrors
import com.onebingwa.app.devices.infrastructure.mapper.toDomain
import com.onebingwa.app.kubelet.domain.Kubelet
import com.onebingwa.app.kubelet.infrastructure.mappers.toHeartbeatRequest
import com.onebingwa.app.worker.domain.WorkerCredentialPort
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ApiDeviceRemoteAdapter @Inject constructor(
    private val apiService: ApiService,
    private val workerCredentials: WorkerCredentialPort,
    private val kubelet: Kubelet,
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

    override suspend fun renewLease(deviceId: DeviceId): Device {
        val response = if (workerCredentials.hasCredential()) {
            apiService.renewWorkerLease(kubelet.snapshot().toHeartbeatRequest())
        } else {
            apiService.renewDeviceLease(deviceId.toString())
        }
        if (!response.isSuccessful) {
            val message = UserFacingErrors.of(
                response.errorBody()?.toApiError()?.message,
                "Could not renew device online status",
            )
            throw Exception(message)
        }
        return response.body()?.data?.toDomain()
            ?: throw Exception("Could not renew device online status")
    }

    override suspend fun markOffline(deviceId: DeviceId) {
        val response = if (workerCredentials.hasCredential()) {
            apiService.markWorkerOffline()
        } else {
            apiService.markDeviceOffline(deviceId.toString())
        }
        if (!response.isSuccessful) {
            val message = UserFacingErrors.of(
                response.errorBody()?.toApiError()?.message,
                "Could not mark device offline",
            )
            throw Exception(message)
        }
    }
}
