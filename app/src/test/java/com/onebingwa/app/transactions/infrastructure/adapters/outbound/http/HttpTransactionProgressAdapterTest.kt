package com.onebingwa.app.transactions.infrastructure.adapters.outbound.http

import com.google.gson.Gson
import com.onebingwa.app.data.remote.api.ApiService
import com.onebingwa.app.outbox.domain.StaleCommandLeaseException
import com.onebingwa.app.worker.infrastructure.dto.CommandResultRequest
import com.onebingwa.app.worker.infrastructure.dto.CommandUssdResponsesRequest
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import retrofit2.Response


class HttpTransactionProgressAdapterTest {

    private val api = mockk<ApiService>()
    private val adapter = HttpTransactionProgressAdapter(api, Gson())
    private val commandId = "dddddddd-dddd-4ddd-8ddd-dddddddddddd"

    @Test
    fun `posts result by commandId`() = runTest {
        val pathSlot = slot<String>()
        val bodySlot = slot<CommandResultRequest>()
        coEvery {
            api.postCommandResult(capture(pathSlot), capture(bodySlot))
        } returns Response.success(Unit)

        adapter.reportResult(
            commandId = commandId,
            fencingToken = 3,
            sequence = 2,
            status = "succeeded",
            message = "ok",
        )

        assertEquals(commandId, pathSlot.captured)
        assertEquals(3L, bodySlot.captured.fencingToken)
        assertEquals(2L, bodySlot.captured.sequence)
        assertEquals("succeeded", bodySlot.captured.status)
    }

    @Test
    fun `posts ussd batch by commandId`() = runTest {
        val bodySlot = slot<CommandUssdResponsesRequest>()
        coEvery {
            api.postCommandUssdResponses(eq(commandId), capture(bodySlot))
        } returns Response.success(Unit)

        adapter.reportUssdScreen(
            commandId = commandId,
            fencingToken = 7,
            sequence = 1,
            message = "Enter amount",
        )

        assertEquals(7L, bodySlot.captured.fencingToken)
        assertEquals(1, bodySlot.captured.events.size)
        assertEquals("Enter amount", bodySlot.captured.events.single().payload["message"])
    }

    @Test
    fun `409 throws StaleCommandLeaseException`() = runTest {
        coEvery {
            api.postCommandUssdResponses(any(), any())
        } returns Response.error(409, "".toResponseBody(null))

        assertThrows(StaleCommandLeaseException::class.java) {
            kotlinx.coroutines.runBlocking {
                adapter.reportUssdScreen(
                    commandId = commandId,
                    fencingToken = 1,
                    sequence = 1,
                    message = "x",
                )
            }
        }
    }

    @Test
    fun `410 throws StaleCommandLeaseException`() = runTest {
        coEvery {
            api.postCommandResult(any(), any())
        } returns Response.error(410, "".toResponseBody(null))

        assertThrows(StaleCommandLeaseException::class.java) {
            kotlinx.coroutines.runBlocking {
                adapter.reportResult(
                    commandId = commandId,
                    fencingToken = 1,
                    sequence = 1,
                    status = "failed",
                    message = null,
                )
            }
        }
        coVerify(exactly = 1) { api.postCommandResult(any(), any()) }
    }
}
