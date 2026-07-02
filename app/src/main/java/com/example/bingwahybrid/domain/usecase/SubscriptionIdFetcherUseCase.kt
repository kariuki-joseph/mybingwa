package com.example.bingwahybrid.domain.usecase

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager
import android.telephony.SubscriptionManager
import android.util.Log
import androidx.core.content.ContextCompat
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.settings.repository.SettingsRepository
import javax.inject.Inject

class SubscriptionIdFetcherUseCase @Inject constructor(
    private val context: Context,
    private val settingsRepository: SettingsRepository,
) {

    @SuppressLint("MissingPermission")
    suspend fun getUssdSubscriptionId(): Int {
        val useSim2 = settingsRepository.getSetting(AppSetting.DIAL_USSD_VIA_SIM_2).toBoolean()
        val simSlot = if (useSim2) 2 else 1

        return getSubscriptionIdForSimSlot(simSlot)
            ?: throw Exception("No valid SIM card detected in Slot $simSlot. Please insert a SIM card then try again.")
    }

    suspend fun getSmsSimSubscriptionId(): Int {
        val useSim2 = settingsRepository.getSetting(AppSetting.SEND_SMS_VIA_SIM_2).toBoolean()
        val simSlot = if (useSim2) 2 else 1

        return getSubscriptionIdForSimSlot(simSlot)
            ?: throw Exception("No valid SIM card detected in Slot $simSlot. Please insert a SIM card then try again.")
    }

    @SuppressLint("MissingPermission")
    fun getSubscriptionIdForSimSlot(simSlot: Int): Int? {
        val simSlotIndex = simSlot - 1
        val subscriptionManager =
            context.getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE) as SubscriptionManager
        val activeSubscriptionInfoList =
            subscriptionManager.activeSubscriptionInfoList ?: return null
        return activeSubscriptionInfoList.getOrNull(simSlotIndex)?.subscriptionId
    }

    @SuppressLint("MissingPermission")
    suspend fun getUssdPhoneAccountHandle(): PhoneAccountHandle {
        val useSim2 = settingsRepository.getSetting(AppSetting.DIAL_USSD_VIA_SIM_2).toBoolean()
        val simSlot = if (useSim2) 2 else 1

        return getPhoneAccountHandleForSimSlot(simSlot)
            ?: throw Exception("Could not get AccountHandle to run USSD")
    }

    @SuppressLint("MissingPermission")
    private fun getPhoneAccountHandleForSimSlot(simSlot: Int): PhoneAccountHandle? {
        val telecomManager = context.getSystemService(Context.TELECOM_SERVICE) as TelecomManager
        val subscriptionManager =
            context.getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE) as SubscriptionManager

        val activeSubscriptionInfoList =
            subscriptionManager.activeSubscriptionInfoList ?: return null
        val subscriptionInfo = activeSubscriptionInfoList.getOrNull(simSlot - 1) ?: return null

        val phoneAccountHandles = telecomManager.callCapablePhoneAccounts
        return phoneAccountHandles.firstOrNull { it.id.contains(subscriptionInfo.iccId) }
    }

    fun getSlotFromSubId(subId: Int): Int {
        try {
            val sm =
                context.getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE) as SubscriptionManager

            if (sm.activeSubscriptionInfoList == null) {
                return -1
            }

            for (s in sm.activeSubscriptionInfoList!!) {
                if (s.subscriptionId == subId) {
                    return s.simSlotIndex
                }
            }
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
        return -1
    }
}