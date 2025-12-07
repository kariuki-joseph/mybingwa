package com.example.bingwahybrid.domain.utils

import com.example.bingwahybrid.domain.enums.AppMode

object Constants {
    private val APP_MODE = AppMode.TESTING
    const val APP_NAME = "Bingwa Hybrid"
    const val CLIENT_TYPE = "BingwaHybrid"
    const val APP_VERSION = "2.4.6"
    const val DATABASE_NAME = "app_database"
    val BASE_URL = when (APP_MODE) {
        AppMode.PRODUCTION -> "https://api.bingwahybrid.com"
        AppMode.TESTING -> "https://test.api.bingwahybrid.com"
        AppMode.DEVELOPMENT -> "http://192.168.100.22:4555"
    }

    const val KEY_PREFS_NAME = "bingwa_prefs"
    const val KEY_ACCESS_TOKEN = "access_token"
    const val AIRTIME_SUBSCRIPTION_USSD_CODE = "*140*AMT*BH#"
    const val HYBRID_PUBLIC_KEY =
        "LS0tLS1CRUdJTiBQVUJMSUMgS0VZLS0tLS0KTUlJQklqQU5CZ2txaGtpRzl3MEJBUUVGQUFPQ0FROEFNSUlCQ2dLQ0FRRUF0eTdVWkw1d1FBOFlNNGJDNTFaQgpaaDYrU05WMVB3VGY2RFpvZGFDOWxEK0VDZFNSUkV2d1c1akMxQkVwZ2loWkZic1dmcE11ZDh2WURWRVR0Z0NxCm1jOGh4VFJ1QVVqQXo1cnBhZVhQbkljeWFQTENsTHczdjVNTnpKdmRNb3QrYXlFbEV1cnZTenpYYjl3UnZHVTEKdGR0Z0V3VlZzYlQ5cjJKVkZnT1dIeTlVb21vbU1ZYUpCMnROdG1Ya052TGdJWDFwbmtkOVMyNUFzanh1WklQRwova1V4VTJiUjh5c1MvcUN3dCsvRnh6ZitxVkN2NWwzTk5EY2MxNURqSE5oeTBrRVVMKytLMFFzeHh6T0VBSDcyCnRPRjd0a2ZPRHVuenMyWHFvaU1RVEZzV0xZWXJweUxvL3BGSnRHemYyMzFXWUo3NllwMUNJR1FMT05keXJYeVIKeFFJREFRQUIKLS0tLS1FTkQgUFVCTElDIEtFWS0tLS0tCg=="
}
    