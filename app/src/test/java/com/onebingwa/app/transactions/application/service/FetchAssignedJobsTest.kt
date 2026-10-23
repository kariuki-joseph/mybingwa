package com.onebingwa.app.transactions.application.service

import com.onebingwa.app.data.remote.api.ApiService
import com.onebingwa.app.data.remote.api.response.ApiResponse
import com.onebingwa.app.transactions.application.ports.outbound.ActiveJobLeasePort
import com.onebingwa.app.transactions.domain.model.JobLease
import com.onebingwa.app.worker.infrastructure.dto.AssignedJobDto
import com.onebingwa.app.worker.infrastructure.dto.AssignedJobSpecDto
import com.onebingwa.app.worker.infrastructure.dto.ClaimedUssdStepDto
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import retrofit2.Response
import java.util.UUID

class FetchAssignedJobsTest {

    private val api = mockk<ApiService>()
    private val executeAssignedJob = mockk<ExecuteAssignedJob>(relaxed = true)
    private val lease = FakeLease()
    private val fetch = FetchAssignedJobs(api, executeAssignedJob, lease)

    @Test
    fun `claim fetches assigned job and hands it to the executor`() = runTest {
        val commandId = "11111111-1111-4111-8111-111111111111"
        val assigned = AssignedJobDto(
            commandId = commandId,
            fencingToken = 2,
            leaseTtlSeconds = 40,
            jobTimeoutSeconds = 40,
            job = AssignedJobSpecDto(
                offerCode = "ocr",
                ussdCode = "*544#",
                amount = 50,
                recipient = "0712345678",
                clusterId = "bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbbb",
                ussdSteps = listOf(
                    ClaimedUssdStepDto(type = "SELECT", pattern = "Daily", tags = listOf("checkout")),
                ),
            ),
        )
        coEvery { api.getAssignedJobs() } returns Response.success(
            ApiResponse(success = true, message = "ok", data = listOf(assigned)),
        )

        fetch.execute()

        assertEquals(commandId, lease.active?.commandId)
        assertEquals(2L, lease.active?.fencingToken)
        coVerify { executeAssignedJob.execute(assigned) }
    }

    @Test
    fun `empty claim clears active lease`() = runTest {
        lease.replaceActive(
            JobLease.create(commandId = "cmd", fencingToken = 1, leaseTtlSeconds = 40),
        )
        coEvery { api.getAssignedJobs() } returns Response.success(
            ApiResponse(success = true, message = "ok", data = emptyList()),
        )

        fetch.execute()

        assertNull(lease.active)
    }

    private class FakeLease : ActiveJobLeasePort {
        override var active: JobLease? = null
            private set

        override fun currentNodeAttempts(): Int = if (active == null) 0 else 1

        override fun replaceActive(lease: JobLease?) {
            active = lease
        }

        override fun bindLocalTransaction(transactionId: UUID) {
            active = active?.bind(transactionId)
        }

        override fun leaseFor(transactionId: UUID): JobLease? =
            active?.takeIf { it.localTransactionId == transactionId }

        override suspend fun renewActive() = Unit

        override suspend fun renewForCheckout(waitBudgetMs: Long) = Unit

        override fun remainingLeaseMs(): Long = 60_000L

        override fun clearActive() {
            active = null
        }
    }
}
