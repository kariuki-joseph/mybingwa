package com.onebingwa.app.commandcentre.infrastructure.adapters.inbound.fcm

import com.google.gson.Gson
import com.onebingwa.app.commandcentre.application.ports.inbound.ReceiveCommand
import com.onebingwa.app.commandcentre.application.ports.inbound.ReceiveEvent
import com.onebingwa.app.commandcentre.domain.model.Command
import com.onebingwa.app.commandcentre.infrastructure.adapters.inbound.centrifugo.CentrifugoCommandIngressAdapter
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class FcmCommandIngressAdapterTest {

    private val receiveCommand = mockk<ReceiveCommand>(relaxed = true)
    private val adapter = FcmCommandIngressAdapter(
        CentrifugoCommandIngressAdapter(receiveCommand, mockk<ReceiveEvent>(relaxed = true), Gson()),
        Gson(),
    )

    @Test
    fun `dispatches offers sync with cluster_id and command_id`() = runTest {
        adapter.onMessage(
            mapOf(
                "command_id" to "cmd-sync-1",
                "command" to "offers.sync",
                "payload" to """{"cluster_id":"cluster-1","offer_code":"sms_gitft_11"}""",
            ),
        )

        val captured = slot<Command>()
        coVerify(exactly = 1) { receiveCommand.execute(capture(captured)) }
        val command = captured.captured
        assertEquals("cmd-sync-1", command.id.value)
        assertEquals("offers.sync", command.name.value)
        assertEquals("cluster-1", command.payload["cluster_id"])
        assertEquals("sms_gitft_11", command.payload["offer_code"])
    }
}
