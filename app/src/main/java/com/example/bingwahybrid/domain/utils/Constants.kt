package com.example.bingwahybrid.domain.utils

import com.example.bingwahybrid.domain.enums.AppMode

object Constants {
    private val APP_MODE = AppMode.PRODUCTION
    const val APP_NAME = "Bingwa Hybrid"
    const val CLIENT_TYPE = "BingwaHybrid"
    const val APP_VERSION = "2.4.5"
    const val DATABASE_NAME = "app_database"
    val BASE_URL = when (APP_MODE) {
        AppMode.PRODUCTION -> "https://api.bingwahybrid.com"
        AppMode.TESTING -> "https://test.api.bingwahybrid.com"
        AppMode.DEVELOPMENT -> "http://192.168.100.22:4555"
    }

    const val KEY_PREFS_NAME =  "bingwa_prefs"
    const val KEY_ACCESS_TOKEN = "access_token"
    const val AIRTIME_SUBSCRIPTION_USSD_CODE = "*140*AMT*BH#"
}
    