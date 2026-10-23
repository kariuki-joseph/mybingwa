package com.onebingwa.app.devices.infrastructure.adapter

import com.onebingwa.app.data.remote.api.mapper.toApiError
import com.onebingwa.app.data.remote.api.ApiService
import com.onebingwa.app.devices.domain.model.Device
import com.onebingwa.app.devices.application.ports.outbound.DeviceRemotePort
import com.onebingwa.app.devices.infrastructure.UserFacingErrors
import com.onebingwa.app.devices.infrastructure.dto.ClaimDeviceRequest
import com.onebingwa.app.devices.infrastructure.dto.RegisterDeviceFcmTokenRequest
import com.onebingwa.app.devices.infrastructure.mapper.toDomain
import com.onebingwa.app.security.domain.PublicKeyProvider
import com.onebingwa.app.worker.application.ports.outbound.WorkerCredentialPort
import com.onebingwa.app.worker.domain.CONNECT_NAMESPACE
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ApiDeviceRemoteAdapter @Inject constructor(
    private val apiService: ApiService,
    private val workerCredentials: WorkerCredentialPort,
    private val publicKeyProvider: PublicKeyProvider,
) : DeviceRemotePort {

    override suspend fun claim(): Device {
        val response = apiService.claimDevice(
            ClaimDeviceRequest(publicKey = publicKeyProvider.getLocalPublicKeyString()),
        )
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

    override suspend fun renewLease(slug: String): Device {
        val response = if (workerCredentials.hasWorkerCredential()) {
            apiService.renewWorkerLease()
        } else {
            apiService.renewDeviceLease(slug)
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

    override suspend fun markOffline(slug: String) {
        val response = if (workerCredentials.hasWorkerCredential()) {
            apiService.markWorkerOffline()
        } else {
            apiService.markDeviceOffline(slug)
        }
        if (!response.isSuccessful) {
            val message = UserFacingErrors.of(
                response.errorBody()?.toApiError()?.message,
                "Could not mark device offline",
            )
            throw Exception(message)
        }
    }

    override suspend fun registerFcmToken(token: String) {
        val connectClusterId = CONNECT_NAMESPACE.takeIf {
            !workerCredentials.getCredential(it).isNullOrBlank()
        }
        val response = apiService.registerDeviceFcmToken(
            RegisterDeviceFcmTokenRequest(token),
            clusterId = connectClusterId,
        )
        if (!response.isSuccessful) {
            val message = UserFacingErrors.of(
                response.errorBody()?.toApiError()?.message,
                "Could not register FCM token",
            )
            throw Exception(message)
        }
    }
}
