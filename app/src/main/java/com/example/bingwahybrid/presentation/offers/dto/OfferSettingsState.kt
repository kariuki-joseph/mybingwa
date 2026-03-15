package com.example.bingwahybrid.presentation.offers.dto

data class OfferSettingsState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val autoReschedule: Boolean = false,
    val autoRescheduleRunTime: String = "00:01",
    val ussdTimeoutSeconds: Int = 40,
    val autoRetry: Boolean = false,
    val numberOfRetries: Int = 1,
    val retryIntervalMins: Int = 1,
    val autoRetryConnectionProblems: Boolean = true,
    val strictMode: Boolean = false,
)