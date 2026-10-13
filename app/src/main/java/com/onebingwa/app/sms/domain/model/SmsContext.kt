package com.onebingwa.app.sms.domain.model

import java.util.UUID

data class SmsContext(
    val message: String,
    val sender: String,
    val simSlot: Int,
    val fingerprint: String,
    val subscriptionId: Int? = null,
    val namespace: String? = null,
    val offerId: String? = null,
    /** Server payment/workflow id when relayed from the control plane. */
    val remoteTransactionId: UUID? = null,
    /** Assignment/lease id for this scheduling attempt (command ack identity). */
    val commandId: String? = null,
)
