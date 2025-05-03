package com.example.bingwahybrid.domain.utils

import com.example.bingwahybrid.domain.enums.SmsType

fun getSmsType(message: String): SmsType {
    return when {
        // Check for SiteLink message by specific code pattern at the start
        message.startsWith("BHSL") -> SmsType.SITE_LINK

        // Check for Till message by regex pattern
        Regex(
            "received from \\d{9,12}",
            RegexOption.IGNORE_CASE
        ).containsMatchIn(message) -> SmsType.TILL

        // Check for Mpesa message by regex pattern
        Regex(
            "received Ksh\\d+(\\.\\d{2})?",
            RegexOption.IGNORE_CASE
        ).containsMatchIn(message) -> SmsType.MPESA

        // Check Recommendation Timeout messages by regex pattern
        Regex("Recommendation for (\\d{9,12}) timed out", RegexOption.IGNORE_CASE).containsMatchIn(
            message
        ) -> SmsType.RECOMMENDATION_TIMEOUT

        // Check Recommendation expired messages by regex pattern
        Regex("Recommendation for (\\d{9,12}) expired", RegexOption.IGNORE_CASE).containsMatchIn(
            message
        ) -> SmsType.RECOMMENDATION_EXPIRED

        // Check Airtime Balance Messages
        Regex(
            "Airtime Bal: ",
            RegexOption.IGNORE_CASE
        ).containsMatchIn(message) -> SmsType.AIRTIME_BALANCE

        // Default case if none match
        else -> throw IllegalArgumentException("Unknown SMS type")
    }
}

fun isAlreadyRecommendedResponse(responseMessage: String): Boolean {
    return responseMessage.contains("already been recommended", ignoreCase = true)
}

fun isInsufficientBalanceResponse(responseMessage: String): Boolean {
    return responseMessage.contains("insufficient account balance", ignoreCase = true)
}

fun isConnectionProblemResponse(responseMessage: String): Boolean {
    return responseMessage.contains("Connection problem", ignoreCase = true)
}

fun isServiceUnavailableResponse(responseMessage: String): Boolean {
    return Regex("Service.*Unavailable", RegexOption.IGNORE_CASE).containsMatchIn(responseMessage)
}


fun isOkoaJahaziFailureResponse(responseMessage: String): Boolean {
    return responseMessage.contains("has Okoa Jahazi and cannot receive bundles", ignoreCase = true)
}

fun isSQLResponseError(responseMessage: String): Boolean {
    return responseMessage.contains("Excessive SQLs", ignoreCase = true)
}

fun isTryAgainLaterResponse(responseMessage: String): Boolean {
    return responseMessage.contains("Sorry we are not able to process your request right now. Please try again later", ignoreCase = true)
}

