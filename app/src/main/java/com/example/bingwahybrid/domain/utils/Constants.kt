package com.example.bingwahybrid.domain.utils

import com.example.bingwahybrid.domain.enums.AppMode

object Constants {
    private val APP_MODE = AppMode.PRODUCTION
    const val APP_NAME = "Bingwa Hybrid"
    const val APP_VERSION = "1.0.15"
    const val DATABASE_NAME = "app_database"
    val BASE_URL = when (APP_MODE) {
        AppMode.PRODUCTION -> "https://api.bingwahybrid.com"
        AppMode.TESTING -> "https://test.api.bingwahybrid.com"
        AppMode.DEVELOPMENT -> "https://test.api.bingwahybrid.com"
    }

    const val KEY_MAX_USSD_RETRIES = "max_ussd_retries"

    const val KEY_PREFS_NAME = "bingwa_prefs"

    const val KEY_ACCESS_TOKEN = "access_token"

    const val IS_APP_ACTIVE = "is_app_active"

    const val AIRTIME_SUBSCRIPTION_USSD_CODE = "*140*AMT*BH#"
}