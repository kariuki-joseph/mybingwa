package com.example.bingwahybrid.domain.utils

object Constants {
    const val APP_NAME = "Bingwa Hybrid"
    const val APP_VERSION = "1.0.15"
    const val DATABASE_NAME = "app_database"
    const val BASE_URL = "https://api.bingwahybrid.com"
//    const val BASE_URL = "https://31cc-102-209-136-66.ngrok-free.app"
    // ussd worker params
    const val KEY_MAX_USSD_RETRIES = "max_ussd_retries"
    // Preferences
    const val KEY_PREFS_NAME = "bingwa_prefs"
    // user
    const val KEY_ACCESS_TOKEN = "access_token"
    // settings
    const val IS_APP_ACTIVE = "is_app_active"
    // airtime (BH = Admin phone)
    const val AIRTIME_SUBSCRIPTION_USSD_CODE = "*140*AMT*BH#"
}