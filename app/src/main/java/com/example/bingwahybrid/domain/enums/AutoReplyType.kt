package com.example.bingwahybrid.domain.enums

enum class AutoReplyType {
    SUCCESS,
    FAILED,
    OFFER_UNAVAILABLE,
    ALREADY_RECOMMENDED,
    APP_PAUSED,
    CUSTOMER_BLOCKED;

    val displayName: String
        get() = when (this) {
            SUCCESS -> "Successful Transaction"
            FAILED -> "Failed Transaction"
            OFFER_UNAVAILABLE -> "Offer Unavailable"
            ALREADY_RECOMMENDED -> "Already Recommended"
            APP_PAUSED -> "App Paused"
            CUSTOMER_BLOCKED -> "Blacklisted Customer"
        }
}

