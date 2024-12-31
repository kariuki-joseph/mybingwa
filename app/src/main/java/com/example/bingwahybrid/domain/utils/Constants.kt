package com.example.bingwahybrid.domain.utils

object Constants {
    const val APP_NAME = "Bingwa Hybrid"
    const val DATABASE_NAME = "app_database"
    const val BASE_URL = "https://api.bingwahybrid.com"
    const val KEY_USSD = "ussd"
    const val KEY_SUBSCRIPTION_ID = "sid"
    const val KEY_USSD_SUCCESS = "success"
    const val KEY_USSD_RESPONSE = "ussd_response"
    const val KEY_TRANSACTION_ID = "transaction_id"
    const val KEY_MAX_USSD_RETRIES = "max_ussd_retries"

    // Preferences
    const val KEY_PREFS_NAME = "bingwa_prefs"

    // user
    const val KEY_AGENT_ID = "agent_id"
    const val KEY_LOGIN_PIN = "login_pin"
    const val KEY_AIRTIME_BALANCE = "airtime_balance"
    const val KEY_ACCESS_TOKEN = "access_token"
    const val KEY_SITE_LINK_URL = "site_link_url"
    const val KEY_SITE_LINK_NAME = "site_link_name"
    const val KEY_SITE_LINK_ACCOUNT_NUMBER = "site_link_account_number"
    const val KEY_SITE_LINK_ACCOUNT_TYPE = "site_link_account_type"

    // settings
    const val SETTING_IS_USER_LOGGED_IN = "is_user_logged_in"
    const val SETTING_IS_ACCOUNT_SUSPENDED = "is_account_suspended"
    const val IS_APP_ACTIVE = "is_app_active"

    // admin
    const val KEY_ADMIN_PHONE = "admin_phone"

    // airtime (BH = Admin phone)
    const val AIRTIME_SUBSCRIPTION_USSD_CODE = "*140*AMT*BH#"

    // subscription
    const val KEY_SUBSCRIPTION_EXPIRY_TIME = "subscription_expiry_time"
}