package com.onebingwa.app.transactions.ussd.domain.enums

sealed class UssdSessionState {
    data object Processing: UssdSessionState()
    data class Success(val response: String): UssdSessionState()
    data class Failure(val reason: String): UssdSessionState()
}