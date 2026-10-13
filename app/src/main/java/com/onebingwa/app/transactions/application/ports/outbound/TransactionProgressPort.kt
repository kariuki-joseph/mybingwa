package com.onebingwa.app.transactions.application.ports.outbound

import java.util.UUID

/**
 * Best-effort progress reports keyed by the **server** transaction id.
 * Never use the local [com.onebingwa.app.transactions.domain.model.Transaction.id] as the path id.
 *
 * The worker device key identifies the reporter; the backend rejects stale lease holders
 * with HTTP 409 ([StaleAssignmentException]). Optional [commandId] further fences the assignment.
 */
interface TransactionProgressPort {
    suspend fun reportResult(
        remoteTransactionId: UUID,
        status: String,
        message: String?,
        kind: String?,
        commandId: String?,
        deviceId: UUID?,
        clusterId: UUID?,
        clusterHeader: String?,
    )

    suspend fun reportUssdScreen(
        remoteTransactionId: UUID,
        message: String,
        commandId: String?,
        deviceId: UUID?,
        clusterId: UUID?,
        clusterHeader: String?,
    )
}

/** Control plane rejected this node's lease for the server transaction (work rescheduled). */
class StaleAssignmentException(
    val remoteTransactionId: UUID,
    val commandId: String?,
    val httpCode: Int = 409,
) : Exception(
    "Stale lease for remoteTransactionId=$remoteTransactionId commandId=$commandId (HTTP $httpCode)",
)
