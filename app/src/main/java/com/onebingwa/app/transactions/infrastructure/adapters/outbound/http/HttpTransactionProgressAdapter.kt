package com.onebingwa.app.transactions.infrastructure.adapters.outbound.http

import android.util.Log
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.onebingwa.app.data.remote.api.ApiService
import com.onebingwa.app.outbox.application.ports.outbound.OutboxDeliveryPort
import com.onebingwa.app.outbox.application.ports.outbound.OutboxLateReportEvent
import com.onebingwa.app.outbox.domain.StaleCommandLeaseException
import com.onebingwa.app.worker.infrastructure.dto.CommandLateReportRequest
import com.onebingwa.app.worker.infrastructure.dto.CommandResultRequest
import com.onebingwa.app.worker.infrastructure.dto.CommandUssdEventDto
import com.onebingwa.app.worker.infrastructure.dto.CommandUssdResponsesRequest
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "HttpTxnProgress"

@Singleton
class HttpTransactionProgressAdapter @Inject constructor(
    private val apiService: ApiService,
    private val gson: Gson,
) : OutboxDeliveryPort {
    override suspend fun reportResult(
        commandId: String,
        fencingToken: Long,
        sequence: Long,
        status: String,
        message: String?,
    ) {
        val body = CommandResultRequest(
            fencingToken = fencingToken,
            sequence = sequence,
            status = status,
            payload = message?.let { mapOf("message" to it) },
        )
        val response = apiService.postCommandResult(commandId, body)
        when {
            response.isSuccessful -> Unit
            response.code() == 409 || response.code() == 410 ->
                throw StaleCommandLeaseException(commandId, response.code())
            else -> Log.w(TAG, "Result POST failed status=${response.code()} commandId=$commandId")
        }
    }

    override suspend fun reportUssdScreen(
        commandId: String,
        fencingToken: Long,
        sequence: Long,
        message: String,
        timestampMs: Long,
    ) {
        val body = CommandUssdResponsesRequest(
            fencingToken = fencingToken,
            events = listOf(
                CommandUssdEventDto(
                    sequence = sequence,
                    eventType = "USSD_SCREEN",
                    payload = mapOf("message" to message),
                    timestamp = Instant.ofEpochMilli(timestampMs).toString(),
                ),
            ),
        )
        val response = apiService.postCommandUssdResponses(commandId, body)
        when {
            response.isSuccessful -> Unit
            response.code() == 409 || response.code() == 410 ->
                throw StaleCommandLeaseException(commandId, response.code())
            else -> Log.w(TAG, "USSD POST failed status=${response.code()} commandId=$commandId")
        }
    }

    override suspend fun lateReport(
        commandId: String,
        fencingToken: Long,
        events: List<OutboxLateReportEvent>,
    ) {
        val mapType = object : TypeToken<Map<String, Any?>>() {}.type
        val body = CommandLateReportRequest(
            fencingToken = fencingToken,
            events = events.map { e ->
                val payload: Map<String, Any?> = runCatching {
                    gson.fromJson<Map<String, Any?>>(e.payloadJson, mapType)
                }.getOrElse { mapOf("raw" to e.payloadJson) }
                CommandUssdEventDto(
                    sequence = e.sequence,
                    eventType = e.eventType,
                    payload = payload,
                    timestamp = Instant.ofEpochMilli(e.timestampMs).toString(),
                )
            },
        )
        val response = apiService.postCommandLateReport(commandId, body)
        if (!response.isSuccessful) {
            Log.w(TAG, "Late-report POST failed status=${response.code()} commandId=$commandId")
        }
    }
}
