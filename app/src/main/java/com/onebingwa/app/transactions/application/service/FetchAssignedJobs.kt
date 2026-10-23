package com.onebingwa.app.transactions.application.service

import android.util.Log
import com.onebingwa.app.data.remote.api.ApiService
import com.onebingwa.app.data.remote.api.mapper.toApiError
import com.onebingwa.app.transactions.application.ports.outbound.ActiveJobLeasePort
import com.onebingwa.app.transactions.domain.model.JobLease
import com.onebingwa.app.worker.infrastructure.dto.AssignedJobDto
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "FetchAssignedJobs"

@Singleton
class FetchAssignedJobs @Inject constructor(
    private val api: ApiService,
    private val executeAssignedJob: ExecuteAssignedJob,
    private val activeJobLease: ActiveJobLeasePort,
) {
    suspend fun execute() {
        val response = api.getAssignedJobs()
        if (!response.isSuccessful) {
            val message = response.errorBody()?.toApiError()?.message ?: "Failed to fetch assigned jobs"
            throw Exception(message)
        }
        val jobs = response.body()?.data.orEmpty()
        val job = jobs.firstOrNull {
            it.commandId.isNotBlank() &&
                it.fencingToken > 0 &&
                !it.job.offerCode.isNullOrBlank() &&
                !it.job.ussdCode.isNullOrBlank() &&
                !it.job.clusterId.isNullOrBlank() &&
                !it.job.recipient.isNullOrBlank() &&
                it.job.ussdSteps.isNotEmpty()
        }
        activeJobLease.replaceActive(job?.toJobLease())
        if (job == null) {
            Log.i(TAG, "No assigned job")
            return
        }
        executeAssignedJob.execute(job)
    }
}

private fun AssignedJobDto.toJobLease(): JobLease = JobLease.create(
    commandId = commandId,
    fencingToken = fencingToken,
    leaseTtlSeconds = leaseTtlSeconds,
)
