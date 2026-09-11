package com.onebingwa.app.worker.infrastructure

import com.onebingwa.app.data.remote.api.mapper.toApiError
import com.onebingwa.app.data.remote.api.ApiService
import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.offers.domain.model.OfferVerificationInfo
import com.onebingwa.app.offers.infrastructure.mapper.toDomain
import com.onebingwa.app.worker.domain.GroupEnrollment
import com.onebingwa.app.worker.domain.GroupJoinPort
import com.onebingwa.app.worker.domain.GroupWorkerProfile
import com.onebingwa.app.worker.domain.QrPayload
import com.onebingwa.app.worker.domain.WorkerCredentialPort
import com.onebingwa.app.worker.infrastructure.dto.EnrollGroupDeviceRequest
import com.onebingwa.app.worker.infrastructure.dto.toDomain
import com.onebingwa.app.worker.infrastructure.dto.toWorkerProfile
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ApiGroupJoinAdapter @Inject constructor(
    private val apiService: ApiService,
    private val workerCredentials: WorkerCredentialPort,
) : GroupJoinPort {

    override suspend fun preview(payload: QrPayload): String {
        val response = apiService.previewGroupEnrollment(payload.previewUrl())
        if (!response.isSuccessful) {
            val message = response.errorBody()?.toApiError()?.message
                ?: "Join code is invalid or expired"
            throw Exception(message)
        }
        return response.body()?.data?.clusterName?.takeIf { it.isNotBlank() }
            ?: throw Exception("Join code is invalid or expired")
    }

    override suspend fun enroll(payload: QrPayload, model: String): GroupEnrollment {
        val response = apiService.enrollGroupDevice(
            url = payload.enrollUrl(),
            body = EnrollGroupDeviceRequest(
                token = payload.t,
                model = model.trim().take(80),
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
        if (data.credential.isBlank()) {
            throw Exception("Server did not return a device key")
        }
        return data.toDomain()
    }

    override suspend fun downloadGroupOffers(
        groupId: String,
    ): List<Pair<Offer, OfferVerificationInfo>> {
        val response = apiService.getWorkerOffers(groupId)
        if (!response.isSuccessful) {
            val message = response.errorBody()?.toApiError()?.message
                ?: "Could not download group offers"
            throw Exception(message)
        }
        return response.body()?.data.orEmpty().map { it.toDomain(groupId) }
    }

    override suspend fun downloadGroupProfile(groupId: String): GroupWorkerProfile? {
        val response = apiService.getWorkerProfile(groupId)
        if (!response.isSuccessful) return null
        val data = response.body()?.data ?: return null
        return data.toWorkerProfile(groupId)
    }

    override suspend fun leaveGroup(groupId: String) {
        val response = apiService.leaveWorkerGroup(groupId, headerGroupId = groupId)
        if (!response.isSuccessful) {
            val message = response.errorBody()?.toApiError()?.message
                ?: "Could not leave this group"
            throw Exception(message)
        }
    }
}
