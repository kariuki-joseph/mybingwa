package com.onebingwa.app.domain.utils

import com.onebingwa.app.domain.enums.AppMode

object Constants {
    private val APP_MODE = AppMode.TESTING
    const val APP_NAME = "OneBingwa"
    const val CLIENT_TYPE = "OneBingwa"
    const val APP_VERSION = "2.6.22"
    const val DATABASE_NAME = "app_database"
    const val LOCAL_API = "https://7351-2c0f-fe38-22a0-69da-e9f3-c3b6-4412-50d7.ngrok-free.app/"
    val BASE_URL = when (APP_MODE) {
        AppMode.PRODUCTION -> "https://api.onebingwa.com/"
        AppMode.TESTING -> "https://dev.api.onebingwa.com/"
        AppMode.DEVELOPMENT -> LOCAL_API
    }
    const val CENTRIFUGO_WS_URL = "wss://ws.refpesa.com/connection/websocket"
    const val SOCKET_URL = "http://192.168.100.227:8080"
    const val KEY_PREFS_NAME = "onebingwa_prefs"
    const val AIRTIME_SUBSCRIPTION_USSD_CODE = "*140*AMT*BH#"
    const val HYBRID_PUBLIC_KEY =
        "LS0tLS1CRUdJTiBQVUJMSUMgS0VZLS0tLS0KTUlJQklqQU5CZ2txaGtpRzl3MEJBUUVGQUFPQ0FROEFNSUlCQ2dLQ0FRRUFqSndndytSMXJCOEx6V1hTWTh0eQp4L2NuWkpmTHMyYzkvZDE3cFZOU2pPSVpPbTd4Vis0SmRXOE05cmxMK1JvdUd0NWo4ZnYyczZFaWxBSDNJdXd2CktqbHdmT0VFQythTUdNZlhIdEtMMTBBaVV5c3BaRGJ3UUVrU1N0MDZPZ3p6MGtCS3YzRUVzMkQzYmc4di9WOGkKRldjYzFIOTErSHZra3hiSHBweDhWNUFoTVRMTkZXMllISDBiSUJ0TEd0WjViUSsxYzY5TmIrQXIrMXRxRWJrUQpzTktGSzdqVmpSb1FQWEo2Mk9QNVBIUG5ZNTNqZEhTT1FVSU9kMnE4ZzNlUWdvQVlRMVNZV2diUzlkSk5MK2hYCm8vbnRoU1Z0SFZtbGhxQ2c0UGNsVnVDYjJLYXZvMXpndUdZZmFzeWdjMTB0MWlZWGQyQ0dwWkNSQ2U0R1NidlkKOHdJREFRQUIKLS0tLS1FTkQgUFVCTElDIEtFWS0tLS0tCg=="
}
