package com.onebingwa.app.transactions.engine.utils

import com.onebingwa.app.sms.domain.utils.isOkoaJahaziFailureResponse
import com.onebingwa.app.sms.domain.utils.isSQLResponseError
import com.onebingwa.app.transactions.application.ports.outbound.LostLeaseAbandonPort

object TransactionFailureMessages {
    const val TIMED_OUT = "Failed: Transaction timed out"
}

fun isTimeoutFailure(response: String): Boolean =
    response.contains(TransactionFailureMessages.TIMED_OUT)

fun isNonRetriableResponse(response: String): Boolean {
    return when {
        response.contains(LostLeaseAbandonPort.MESSAGE) -> true
        isOkoaJahaziFailureResponse(response) -> true
        isSQLResponseError(response) -> true
        else -> false
    }
}