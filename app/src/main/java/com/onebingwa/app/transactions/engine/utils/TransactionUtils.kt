package com.onebingwa.app.transactions.engine.utils

import com.onebingwa.app.sms.domain.utils.isOkoaJahaziFailureResponse
import com.onebingwa.app.sms.domain.utils.isSQLResponseError

fun isNonRetriableResponse(response: String): Boolean {
    return when {
        isOkoaJahaziFailureResponse(response) -> true
        isSQLResponseError(response) -> true
        else -> false
    }
}