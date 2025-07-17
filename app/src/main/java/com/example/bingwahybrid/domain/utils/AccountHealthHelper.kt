package com.example.bingwahybrid.domain.utils

import android.os.Build
import com.example.bingwahybrid.data.remote.api.request.AccountHealthRequest
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.enums.SubscriptionType
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.repository.SubscriptionPlanRepository
import com.example.bingwahybrid.domain.utils.DeviceUtils

object AccountHealthHelper {

    suspend fun generateHealthCheckPayload(
        settingsRepository: SettingsRepository,
        subscriptionPlanRepository: SubscriptionPlanRepository,
    ): AccountHealthRequest {
        val subscriptions = subscriptionPlanRepository.getAllPlans()
        val unlimited = subscriptions.find { it.type == SubscriptionType.UNLIMITED }
        val limited = subscriptions.find { it.type == SubscriptionType.LIMITED }

        return AccountHealthRequest(
            connectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID),
            appVersion = getAppVersion(),
            osVersion = Build.VERSION.RELEASE,
            deviceModel = DeviceUtils.getDeviceModel(),
            localTime = System.currentTimeMillis(),
            unlimitedSubscriptionLimit = unlimited?.limit ?: 0L,
            limitedSubscriptionLimit = limited?.limit ?: 0L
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
