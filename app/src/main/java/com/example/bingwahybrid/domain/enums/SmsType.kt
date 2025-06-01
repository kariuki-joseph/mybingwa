package com.example.bingwahybrid.domain.enums

enum class SmsType(
    val pattern: String,
    val settingKey: AppSetting? = null,
    val errorMessage: String = "Not allowed to process messages"
) {
    SITE_LINK(
        pattern = "^BHSL",
        settingKey = AppSetting.PROCESS_SITE_LINK_MESSAGES,
        errorMessage = "Not allowed to process SiteLink messages"
    ),
    TILL(
        pattern = "received from \\d{9,12}",
        settingKey = AppSetting.PROCESS_TILL_MESSAGES,
        errorMessage = "Not allowed to process Till messages"
    ),
    MPESA(
        pattern = "received Ksh\\d+(\\.\\d{2})?",
        settingKey = AppSetting.PROCESS_MPESA_MESSAGES,
        errorMessage = "Not allowed to process M-Pesa messages"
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
        pattern = "You have successfully recommended offer to \\d+"
    );

    fun matches(message: String): Boolean =
        pattern.toRegex(RegexOption.IGNORE_CASE).containsMatchIn(message)
}