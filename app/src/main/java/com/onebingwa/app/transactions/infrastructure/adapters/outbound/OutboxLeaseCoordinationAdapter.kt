package com.onebingwa.app.transactions.infrastructure.adapters.outbound

import com.onebingwa.app.outbox.application.ports.outbound.OutboxLeaseCoordinationPort
import com.onebingwa.app.outbox.domain.StaleCommandLeaseException
import com.onebingwa.app.transactions.application.ports.outbound.ActiveJobLeasePort
import com.onebingwa.app.transactions.application.ports.outbound.LostLeaseAbandonPort
import com.onebingwa.app.transactions.application.ports.outbound.StaleAssignmentException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OutboxLeaseCoordinationAdapter @Inject constructor(
    private val activeJobLease: ActiveJobLeasePort,
    private val abandonLostLease: LostLeaseAbandonPort,
) : OutboxLeaseCoordinationPort {
    override fun activeCommandId(): String? = activeJobLease.active?.commandId

    override suspend fun renewIfHolding(commandId: String) {
        if (activeJobLease.active?.commandId != commandId) return
        try {
            activeJobLease.renewActive()
        } catch (e: StaleAssignmentException) {
            throw StaleCommandLeaseException(e.commandId, e.httpCode)
        }
    }

    override fun clearIfHolding(commandId: String) {
        if (activeJobLease.active?.commandId == commandId) {
            activeJobLease.clearActive()
        }
    }

    override suspend fun abandon(commandId: String) {
        abandonLostLease.abandon(commandId)
    }
}
