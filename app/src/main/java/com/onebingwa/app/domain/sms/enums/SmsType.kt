package com.onebingwa.app.domain.sms.enums

enum class SmsType(
    val pattern: String,
) {
    // order here matters because of overlapping patterns - more specific patterns should come first
    SITE_LINK(pattern = "^BHSL"),
    PAY_BILL(pattern = "New Utility Balance is"),
    MPESA(pattern = "received Ksh\\d+(\\.\\d{2})?"),
    TILL(pattern = "received from ([0-9*]{9,12})"),
    RECOMMENDATION_TIMEOUT(pattern = "Recommendation for (\\d{9,12}) timed out"),
    RECOMMENDATION_EXPIRED(pattern = "Recommendation for (\\d{9,12}) expired"),
    AIRTIME_BALANCE(pattern = "Airtime Bal: "),
    BINGWA_SOKONI_COMMISSION(pattern = "You have successfully recommended offer to \\d+\\.?");

    fun matches(message: String): Boolean =
        pattern.toRegex(RegexOption.IGNORE_CASE).containsMatchIn(message)
}
