package com.onebingwa.app.worker.infrastructure.adapters

import com.onebingwa.app.data.remote.api.ApiService
import com.onebingwa.app.data.remote.api.mapper.toApiError
import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.offers.infrastructure.mapper.toDomain
import com.onebingwa.app.security.domain.PublicKeyProvider
import com.onebingwa.app.worker.application.ports.outbound.GroupJoinPort
import com.onebingwa.app.worker.application.ports.outbound.WorkerCredentialPort
import com.onebingwa.app.worker.domain.CONNECT_NAMESPACE
import com.onebingwa.app.worker.domain.GroupEnrollment
import com.onebingwa.app.worker.domain.GroupWorkerProfile
import com.onebingwa.app.worker.domain.QrPayload
import com.onebingwa.app.worker.infrastructure.dto.EnrollConnectDeviceRequest
import com.onebingwa.app.worker.infrastructure.dto.EnrollGroupDeviceRequest
import com.onebingwa.app.worker.infrastructure.dto.toDomain
import com.onebingwa.app.worker.infrastructure.dto.toWorkerProfile
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GroupJoinAdapter @Inject constructor(
    private val apiService: ApiService,
    private val workerCredentials: WorkerCredentialPort,
    private val publicKeyProvider: PublicKeyProvider,
) : GroupJoinPort {

    override suspend fun preview(payload: QrPayload): String {
        val response = apiService.previewEnrollment(payload.previewUrl())
        if (!response.isSuccessful) {
            val message = response.errorBody()?.toApiError()?.message
                ?: "Join code is invalid or expired"
            throw Exception(message)
        }
        return response.body()?.data?.displayName()?.takeIf { it.isNotBlank() }
            ?: throw Exception("Join code is invalid or expired")
    }

    override suspend fun enroll(payload: QrPayload, model: String): GroupEnrollment {
        return if (payload.isConnect()) {
            enrollConnect(payload, model)
        } else {
            enrollCluster(payload, model)
        }
    }

    override suspend fun downloadGroupOffers(
        offersHref: String,
        clusterId: String,
    ): List<Offer> {
        val href = offersHref.trim()
        if (href.isEmpty()) return emptyList()
        val response = apiService.getClusterOffers(href, clusterId)
        if (!response.isSuccessful) {
            val message = response.errorBody()?.toApiError()?.message
                ?: "Could not download group offers"
            throw Exception(message)
        }
        return response.body()?.data?.offers.orEmpty().map { it.toDomain(clusterId) }
    }

    override suspend fun downloadGroupProfile(namespace: String): GroupWorkerProfile? {
        val response = apiService.getWorkerProfile(namespace)
        if (!response.isSuccessful) return null
        val data = response.body()?.data ?: return null
        return data.toWorkerProfile()
    }

    override suspend fun leaveGroup(namespace: String) {
        val response = if (namespace == CONNECT_NAMESPACE) {
            apiService.disconnectConnect(namespace)
        } else {
            apiService.leaveWorkerCluster(namespace, headerClusterId = namespace)
        }
        if (!response.isSuccessful) {
            val message = response.errorBody()?.toApiError()?.message
                ?: "Could not leave this group"
            throw Exception(message)
        }
    }

    private suspend fun enrollCluster(payload: QrPayload, model: String): GroupEnrollment {
        val response = apiService.enrollGroupDevice(
            url = payload.enrollUrl(),
            body = EnrollGroupDeviceRequest(
                token = payload.t,
                model = model.trim().take(80),
                publicKey = publicKeyProvider.getLocalPublicKeyString(),
                deviceKey = workerCredentials.getCredential(),
            ),
        )
        if (!response.isSuccessful) {
            val message = response.errorBody()?.toApiError()?.message
                ?: "Could not join this group. Scan a fresh QR."
            throw Exception(message)
        }
        val data = response.body()?.data
            ?: throw Exception("Could not join this group. Scan a fresh QR.")
        if (data.device?.credential.isNullOrBlank()) {
            throw Exception("Server did not return a device key")
        }
        return data.toDomain()
    }

    private suspend fun enrollConnect(payload: QrPayload, model: String): GroupEnrollment {
        val response = apiService.enrollConnectDevice(
            url = payload.enrollUrl(),
            body = EnrollConnectDeviceRequest(
                token = payload.t,
                model = model.trim().take(80),
                publicKey = publicKeyProvider.getLocalPublicKeyString(),
            ),
        )
        if (!response.isSuccessful) {
            val message = response.errorBody()?.toApiError()?.message
                ?: "Could not pair this phone. Scan a fresh QR."
            throw Exception(message)
        }
        val data = response.body()?.data
            ?: throw Exception("Could not pair this phone. Scan a fresh QR.")
        if (data.credential.isBlank()) {
            throw Exception("Server did not return a device key")
        }
        return data.toDomain()
    }
}
