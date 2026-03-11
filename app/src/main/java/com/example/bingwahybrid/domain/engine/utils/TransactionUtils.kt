package com.example.bingwahybrid.domain.engine.utils

import com.example.bingwahybrid.domain.sms.utils.isOkoaJahaziFailureResponse
import com.example.bingwahybrid.domain.sms.utils.isSQLResponseError

fun isNonRetriableResponse(response: String): Boolean {
    return when {
        isOkoaJahaziFailureResponse(response) -> true
        isSQLResponseError(response) -> true
        else -> false
    }
}