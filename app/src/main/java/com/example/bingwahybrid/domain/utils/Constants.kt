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
        "LS0tLS1CRUdJTiBQVUJMSUMgS0VZLS0tLS0KTUlJQklqQU5CZ2txaGtpRzl3MEJBUUVGQUFPQ0FROEFNSUlCQ2dLQ0FRRUFqSndndytSMXJCOEx6V1hTWTh0eQp4L2NuWkpmTHMyYzkvZDE3cFZOU2pPSVpPbTd4Vis0SmRXOE05cmxMK1JvdUd0NWo4ZnYyczZFaWxBSDNJdXd2CktqbHdmT0VFQythTUdNZlhIdEtMMTBBaVV5c3BaRGJ3UUVrU1N0MDZPZ3p6MGtCS3YzRUVzMkQzYmc4di9WOGkKRldjYzFIOTErSHZra3hiSHBweDhWNUFoTVRMTkZXMllISDBiSUJ0TEd0WjViUSsxYzY5TmIrQXIrMXRxRWJrUQpzTktGSzdqVmpSb1FQWEo2Mk9QNVBIUG5ZNTNqZEhTT1FVSU9kMnE4ZzNlUWdvQVlRMVNZV2diUzlkSk5MK2hYCm8vbnRoU1Z0SFZtbGhxQ2c0UGNsVnVDYjJLYXZvMXpndUdZZmFzeWdjMTB0MWlZWGQyQ0dwWkNSQ2U0R1NidlkKOHdJREFRQUIKLS0tLS1FTkQgUFVCTElDIEtFWS0tLS0tCg=="
}