package com.onebingwa.app.transactions.infrastructure.adapters.outbound.http

import android.util.Log
import com.onebingwa.app.data.remote.api.ApiService
import com.onebingwa.app.transactions.application.ports.outbound.StaleAssignmentException
import com.onebingwa.app.transactions.application.ports.outbound.TransactionProgressPort
import com.onebingwa.app.transactions.infrastructure.dto.TransactionResponseBodyDto
import com.onebingwa.app.transactions.infrastructure.dto.UpdateTransactionResultDto
import com.onebingwa.app.transactions.infrastructure.dto.UpdateTransactionUssdDto
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "HttpTxnProgress"

@Singleton
class HttpTransactionProgressAdapter @Inject constructor(
    private val apiService: ApiService,
) : TransactionProgressPort {
    override suspend fun reportResult(
        remoteTransactionId: UUID,
        status: String,
        message: String?,
        kind: String?,
        commandId: String?,
        deviceId: UUID?,
        clusterId: UUID?,
        clusterHeader: String?,
    ) {
        val body = UpdateTransactionResultDto(
            status = status,
            response = message?.let {
                TransactionResponseBodyDto(
                    message = it,
                    kind = kind ?: "final",
                )
            },
            commandId = commandId,
            deviceId = deviceId?.toString(),
            clusterId = clusterId?.toString(),
        )
        val response = apiService.updateTransactionResult(
            id = remoteTransactionId.toString(),
            body = body,
            clusterId = clusterHeader,
        )
        when {
            response.isSuccessful -> Unit
            response.code() == 409 -> throw StaleAssignmentException(
                remoteTransactionId = remoteTransactionId,
                commandId = commandId,
                httpCode = 409,
            )
            else -> Log.w(
                TAG,
                "Result PATCH failed status=${response.code()} remoteId=$remoteTransactionId apiStatus=$status",
            )
        }
    }

    override suspend fun reportUssdScreen(
        remoteTransactionId: UUID,
        message: String,
        commandId: String?,
        deviceId: UUID?,
        clusterId: UUID?,
        clusterHeader: String?,
    ) {
        val response = apiService.updateTransactionUssd(
            id = remoteTransactionId.toString(),
            body = UpdateTransactionUssdDto(
                message = message,
                commandId = commandId,
                deviceId = deviceId?.toString(),
                clusterId = clusterId?.toString(),
            ),
            clusterId = clusterHeader,
        )
        when {
            response.isSuccessful -> Unit
            response.code() == 409 -> throw StaleAssignmentException(
                remoteTransactionId = remoteTransactionId,
                commandId = commandId,
                httpCode = 409,
            )
            else -> Log.w(
                TAG,
                "USSD PATCH failed status=${response.code()} remoteId=$remoteTransactionId",
            )
        }
    }
}
