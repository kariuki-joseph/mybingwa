package com.onebingwa.app.commandcentre.infrastructure.adapters.outbound

import com.onebingwa.app.commandcentre.domain.model.CommandId
import com.onebingwa.app.commandcentre.infrastructure.adapters.outbound.centrifugo.CentrifugoCommandAckAdapter
import com.onebingwa.app.commandcentre.infrastructure.adapters.outbound.http.HttpCommandAckAdapter
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import kotlinx.coroutines.test.runTest
import org.junit.Test

class CompositeCommandAckAdapterTest {

    private val http = mockk<HttpCommandAckAdapter>()
    private val centrifugo = mockk<CentrifugoCommandAckAdapter>()
    private val adapter = CompositeCommandAckAdapter(http, centrifugo)
    private val commandId = CommandId.create("cmd-1")

    @Test
    fun `acks over HTTP first and does not call Centrifugo`() = runTest {
        coEvery { http.ack(any()) } just runs

        adapter.ack(commandId)

        coVerify(exactly = 1) { http.ack(any()) }
        coVerify(exactly = 0) { centrifugo.ack(any()) }
    }

    @Test
    fun `falls back to Centrifugo when HTTP fails`() = runTest {
        coEvery { http.ack(any()) } throws RuntimeException("http down")
        coEvery { centrifugo.ack(any()) } just runs

        adapter.ack(commandId)

        coVerify(exactly = 1) { centrifugo.ack(any()) }
    }
}
