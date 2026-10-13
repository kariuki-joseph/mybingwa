package com.onebingwa.app.transactions.application.service

import com.onebingwa.app.commandcentre.domain.model.DeviceEvent
import com.onebingwa.app.data.remote.api.ApiService
import com.onebingwa.app.data.remote.api.response.ApiResponse
import com.onebingwa.app.offers.application.ports.outbound.OfferRunPort
import com.onebingwa.app.transactions.infrastructure.adapters.inbound.websocket.WorkAvailableEventHandler
import com.onebingwa.app.worker.infrastructure.dto.AssignedWorkDto
import com.onebingwa.app.worker.infrastructure.dto.RenewLeaseRequest
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import retrofit2.Response
import java.util.UUID

class FetchAssignedWorkTest {

    private val api = mockk<ApiService>()
    private val offerRun = mockk<OfferRunPort>(relaxed = true)
    private val fetch = FetchAssignedWork(api, offerRun)
    private val jobId = "11111111-1111-4111-8111-111111111111"

    @Test
    fun `WorkAvailable fetches assigned work and hands it to the runner`() = runTest {
        coEvery { api.getAssignedWork() } returns Response.success(
            ApiResponse(
                success = true,
                message = null,
                data = listOf(
                    AssignedWorkDto(
                        id = jobId,
                        fencingToken = 1,
                        clusterId = "cluster-1",
                        offerCode = "ocr",
                        amount = 5,
                        phone = "0712345678",
                    ),
                ),
            ),
        )

        WorkAvailableEventHandler(fetch).handle(
            DeviceEvent.create(
                id = "evt-work",
                type = "WorkAvailable",
                timestamp = "2026-10-11T13:00:00.000Z",
            ),
        )

        coVerify(exactly = 1) {
            offerRun.run(
                offerCode = "ocr",
                phoneNumbers = listOf("0712345678"),
                amount = 5,
                namespace = "cluster-1",
                remoteTransactionId = UUID.fromString(jobId),
                commandId = null,
            )
        }
        assertEquals(1L, fetch.active?.fencingToken)
    }

    @Test
    fun `renews the active lease with the fencing token and clears it on conflict`() = runTest {
        coEvery { api.getAssignedWork() } returns Response.success(
            ApiResponse(
                success = true,
                message = null,
                data = listOf(
                    AssignedWorkDto(
                        id = jobId,
                        fencingToken = 2,
                        clusterId = "cluster-1",
                        offerCode = "ocr",
                        amount = 5,
                        phone = "0712345678",
                    ),
                ),
            ),
        )
        coEvery { api.renewWorkLease(jobId, RenewLeaseRequest(2)) } returns Response.success(
            ApiResponse(success = true, message = null, data = Unit),
        )

        fetch.execute()
        fetch.renewActive()

        coVerify(exactly = 1) { api.renewWorkLease(jobId, RenewLeaseRequest(2)) }

        coEvery { api.renewWorkLease(jobId, RenewLeaseRequest(2)) } returns Response.error(
            409,
            """{"message":"stale"}""".toResponseBody("application/json".toMediaType()),
        )
        fetch.renewActive()
        assertNull(fetch.active)
    }
}
