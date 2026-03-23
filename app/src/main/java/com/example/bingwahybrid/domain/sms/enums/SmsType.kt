package com.example.bingwahybrid.domain.sms.enums

import com.example.bingwahybrid.domain.enums.AppSetting

enum class SmsType(
    val pattern: String,
    val settingKey: AppSetting? = null,
    val errorMessage: String = "Not allowed to process messages"
) {
    // order here matters because of overlapping patterns - more specific patterns should come first
    SITE_LINK(
        pattern = "^BHSL",
        settingKey = AppSetting.PROCESS_SITE_LINK_MESSAGES,
        errorMessage = "Not allowed to process SiteLink messages"
    ),
    PAY_BILL(
        pattern = "Account Number \\d{9,12}",
        settingKey = AppSetting.PROCESS_PAY_BILL_MESSAGES,
        errorMessage = "Not allowed to process Pay Bill messages"
    ),
    MPESA(
        pattern = "received Ksh\\d+(\\.\\d{2})?",
        settingKey = AppSetting.PROCESS_MPESA_MESSAGES,
        errorMessage = "Not allowed to process M-Pesa messages"
    ),
    TILL(
        pattern = "received from ([0-9*]{9,12})",
        settingKey = AppSetting.PROCESS_TILL_MESSAGES,
        errorMessage = "Not allowed to process Till messages"
    ),
    RECOMMENDATION_TIMEOUT(
        pattern = "Recommendation for (\\d{9,12}) timed out"
    ),
    RECOMMENDATION_EXPIRED(
        pattern = "Recommendation for (\\d{9,12}) expired"
    ),
    AIRTIME_BALANCE(
        pattern = "Airtime Bal: "
    ),
    BINGWA_SOKONI_COMMISSION(
        pattern = "You have successfully recommended offer to \\d+\\.?"
    );

    fun matches(message: String): Boolean =
        pattern.toRegex(RegexOption.IGNORE_CASE).containsMatchIn(message)
}