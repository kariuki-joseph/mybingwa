package com.onebingwa.app.domain.engine.utils

import com.onebingwa.app.domain.sms.utils.isOkoaJahaziFailureResponse
import com.onebingwa.app.domain.sms.utils.isSQLResponseError

fun isNonRetriableResponse(response: String): Boolean {
    return when {
        isOkoaJahaziFailureResponse(response) -> true
        isSQLResponseError(response) -> true
        else -> false
    }
}