package com.onebingwa.app.commandcentre.infrastructure.adapters.outbound.http

import com.onebingwa.app.commandcentre.application.ports.outbound.CommandAckPort
import com.onebingwa.app.commandcentre.domain.model.CommandId
import com.onebingwa.app.data.remote.api.ApiService
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HttpCommandAckAdapter @Inject constructor(
    private val apiService: ApiService,
) : CommandAckPort {
    override suspend fun ack(commandId: CommandId) {
        val response = apiService.ackWorkerCommand(commandId.value)
        if (!response.isSuccessful) {
            throw Exception(
                "HTTP command ack failed status=${response.code()} command_id=$commandId",
            )
        }
    }
}
