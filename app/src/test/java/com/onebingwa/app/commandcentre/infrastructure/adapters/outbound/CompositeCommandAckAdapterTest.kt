package com.onebingwa.app.commandcentre.infrastructure.adapters.outbound

import com.onebingwa.app.commandcentre.domain.model.CommandId
import com.onebingwa.app.commandcentre.infrastructure.adapters.outbound.centrifugo.CentrifugoCommandAckAdapter
import com.onebingwa.app.commandcentre.infrastructure.adapters.outbound.http.HttpCommandAckAdapter
import io.github.centrifugal.centrifuge.ReplyError
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import kotlinx.coroutines.test.runTest
import org.junit.Assert.fail
import org.junit.Test

class CompositeCommandAckAdapterTest {

    private val http = mockk<HttpCommandAckAdapter>()
    private val centrifugo = mockk<CentrifugoCommandAckAdapter>()
    private val adapter = CompositeCommandAckAdapter(http, centrifugo)
    private val commandId = CommandId.create("cmd-1")

    @Test
    fun `acks over Centrifugo RPC first and does not call HTTP`() = runTest {
        coEvery { centrifugo.ack(any()) } just runs

        adapter.ack(commandId)

        coVerify(exactly = 1) { centrifugo.ack(any()) }
        coVerify(exactly = 0) { http.ack(any()) }
    }

    @Test
    fun `falls back to HTTP when Centrifugo RPC fails`() = runTest {
        coEvery { centrifugo.ack(any()) } throws RuntimeException("rpc down")
        coEvery { http.ack(any()) } just runs

        adapter.ack(commandId)

        coVerify(exactly = 1) { http.ack(any()) }
    }

    @Test
    fun `unknown Centrifugo RPC command falls back to HTTP and does not escape ReplyError`() = runTest {
        val replyError = ReplyError(108, "Unknown command", false)
        coEvery { centrifugo.ack(any()) } throws replyError
        coEvery { http.ack(any()) } just runs

        try {
            adapter.ack(commandId)
        } catch (e: ReplyError) {
            fail("ReplyError must not escape CompositeCommandAckAdapter")
        }

        coVerify(exactly = 1) { http.ack(any()) }
    }
}
