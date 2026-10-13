package com.onebingwa.app.transactions.infrastructure.adapters.outbound.http

import com.onebingwa.app.data.remote.api.ApiService
import com.onebingwa.app.transactions.application.ports.outbound.StaleAssignmentException
import com.onebingwa.app.transactions.infrastructure.dto.UpdateTransactionResultDto
import com.onebingwa.app.transactions.infrastructure.dto.UpdateTransactionUssdDto
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.Response
import java.util.UUID

class HttpTransactionProgressAdapterTest {

    private val api = mockk<ApiService>()
    private val adapter = HttpTransactionProgressAdapter(api)
    private val remoteId = UUID.fromString("aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa")

    @Test
    fun `result PATCH uses server transaction id path and body fields`() = runTest {
        val bodySlot = slot<UpdateTransactionResultDto>()
        val pathSlot = slot<String>()
        coEvery {
            api.updateTransactionResult(capture(pathSlot), capture(bodySlot), any())
        } returns Response.success(Unit)

        adapter.reportResult(
            remoteTransactionId = remoteId,
            status = "running",
            message = "dialing",
            kind = "partial",
            commandId = "cmd-1",
            deviceId = UUID.fromString("cccccccc-cccc-4ccc-8ccc-cccccccccccc"),
            clusterId = UUID.fromString("bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbbb"),
            clusterHeader = "bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbbb",
        )

        assertEquals(remoteId.toString(), pathSlot.captured)
        assertEquals("running", bodySlot.captured.status)
        assertEquals("cmd-1", bodySlot.captured.commandId)
        assertEquals("dialing", bodySlot.captured.response?.message)
        assertEquals("partial", bodySlot.captured.response?.kind)
        coVerify(exactly = 1) {
            api.updateTransactionResult(
                remoteId.toString(),
                any(),
                "bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbbb",
            )
        }
    }

    @Test
    fun `ussd PATCH uses server transaction id path`() = runTest {
        val bodySlot = slot<UpdateTransactionUssdDto>()
        coEvery {
            api.updateTransactionUssd(eq(remoteId.toString()), capture(bodySlot), any())
        } returns Response.success(Unit)

        adapter.reportUssdScreen(
            remoteTransactionId = remoteId,
            message = "Enter amount",
            commandId = "cmd-1",
            deviceId = null,
            clusterId = null,
            clusterHeader = "cluster",
        )

        assertEquals("Enter amount", bodySlot.captured.message)
        assertEquals("cmd-1", bodySlot.captured.commandId)
    }

    @Test
    fun `throws StaleAssignmentException on 409`() = runTest {
        coEvery {
            api.updateTransactionResult(any(), any(), any())
        } returns Response.error(409, okhttp3.ResponseBody.create(null, ""))

        try {
            adapter.reportResult(
                remoteTransactionId = remoteId,
                status = "succeeded",
                message = null,
                kind = null,
                commandId = "cmd-stale",
                deviceId = null,
                clusterId = null,
                clusterHeader = null,
            )
            throw AssertionError("expected StaleAssignmentException")
        } catch (e: StaleAssignmentException) {
            assertEquals(remoteId, e.remoteTransactionId)
            assertEquals("cmd-stale", e.commandId)
            assertEquals(409, e.httpCode)
        }
    }
}
