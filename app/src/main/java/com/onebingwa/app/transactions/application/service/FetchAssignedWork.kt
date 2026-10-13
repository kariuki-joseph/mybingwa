package com.onebingwa.app.transactions.application.service

import com.onebingwa.app.data.remote.api.ApiService
import com.onebingwa.app.data.remote.api.mapper.toApiError
import com.onebingwa.app.offers.application.ports.outbound.OfferRunPort
import com.onebingwa.app.worker.infrastructure.dto.AssignedWorkDto
import com.onebingwa.app.worker.infrastructure.dto.RenewLeaseRequest
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FetchAssignedWork @Inject constructor(
    private val api: ApiService,
    private val offerRun: OfferRunPort,
) {
    @Volatile
    var active: AssignedWorkDto? = null
        private set

    suspend fun execute() {
        val response = api.getAssignedWork()
        if (!response.isSuccessful) {
            val message = response.errorBody()?.toApiError()?.message ?: "Failed to fetch assigned work"
            throw Exception(message)
        }
        val jobs = response.body()?.data.orEmpty()
        val job = jobs.firstOrNull { it.offerCode.isNotBlank() && it.clusterId.isNotBlank() }
        active = job
        if (job == null) return
        val phone = job.phone?.trim().orEmpty()
        if (phone.isEmpty()) return
        offerRun.run(
            offerCode = job.offerCode,
            phoneNumbers = listOf(phone),
            amount = job.amount,
            namespace = job.clusterId,
            remoteTransactionId = runCatching { UUID.fromString(job.id) }.getOrNull(),
            commandId = null,
        )
    }

    suspend fun renewActive() {
        val job = active ?: return
        val response = api.renewWorkLease(job.id, RenewLeaseRequest(job.fencingToken))
        if (response.code() == 409) {
            active = null
            return
        }
        if (!response.isSuccessful) {
            val message = response.errorBody()?.toApiError()?.message ?: "Failed to renew lease"
            throw Exception(message)
        }
    }
}
