package com.example.bingwahybrid.domain.sms.utils

import com.example.bingwahybrid.domain.sms.enums.SmsType

fun getSmsType(message: String): SmsType {
    val normalized = message.trim()
    return SmsType.entries
        .firstOrNull { it.matches(normalized) }
        ?: throw IllegalArgumentException("Unknown SMS type")
}

fun isAlreadyRecommendedResponse(responseMessage: String): Boolean {
    return responseMessage.contains("already been recommended", ignoreCase = true)
}

fun isInsufficientBalanceResponse(responseMessage: String): Boolean {
    return responseMessage.contains("insufficient airtime", ignoreCase = true) ||
            responseMessage.contains("insufficient account balance", ignoreCase = true) ||
            responseMessage.contains("insufficient balance", ignoreCase = true) ||
            responseMessage.contains("not enough airtime", ignoreCase = true)
}

fun isConnectionProblemResponse(responseMessage: String): Boolean {
    return responseMessage.contains("Connection problem", ignoreCase = true)
}


fun isOkoaJahaziFailureResponse(responseMessage: String): Boolean {
    return responseMessage.contains("has Okoa Jahazi and cannot receive bundles", ignoreCase = true)
}

fun isSQLResponseError(responseMessage: String): Boolean {
    return responseMessage.contains("Excessive SQLs", ignoreCase = true)
}

