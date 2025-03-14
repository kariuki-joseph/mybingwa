package com.example.bingwahybrid.domain.utils

import android.os.Build
import com.example.bingwahybrid.data.remote.api.request.AccountHealthRequest
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.repository.SubscriptionPlanRepository

object AccountHealthHelper {

    suspend fun generateHealthCheckPayload(
        settingsRepository: SettingsRepository,
        subscriptionPlanRepository: SubscriptionPlanRepository
    ): AccountHealthRequest {
        return AccountHealthRequest(
            connectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID),
            appVersion = getAppVersion(),
            osVersion = Build.VERSION.RELEASE,
            deviceModel = "${Build.MANUFACTURER} ${Build.MODEL}",
            localTime = System.currentTimeMillis(),
            subscriptions = subscriptionPlanRepository.getAllPlans()
        )
    }

    private fun getAppVersion(): String {
        return try {
            return Constants.APP_VERSION
        } catch (e: Exception) {
            "Unknown"
        }
    }
}
