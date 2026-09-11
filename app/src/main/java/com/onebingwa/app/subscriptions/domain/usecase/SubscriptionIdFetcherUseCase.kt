package com.onebingwa.app.subscriptions.domain.usecase

import android.annotation.SuppressLint
import android.content.Context
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager
import android.telephony.SubscriptionInfo
import android.telephony.SubscriptionManager
import com.onebingwa.app.domain.enums.AppSetting
import com.onebingwa.app.settings.domain.repository.SettingsRepository
import com.onebingwa.app.sim.domain.SimCardService
import javax.inject.Inject

class SubscriptionIdFetcherUseCase @Inject constructor(
    private val context: Context,
    private val settingsRepository: SettingsRepository,
    private val simCardService: SimCardService,
) {

    @SuppressLint("MissingPermission")
    suspend fun getUssdSubscriptionId(preferredSlot: Int? = null): Int {
        val simSlot = preferredSlot ?: ussdSimSlotFromSettings()

        return resolveSubscriptionId(simSlot)
            ?: throw Exception("No valid SIM card detected in Slot $simSlot. Please insert a SIM card then try again.")
    }

    suspend fun getSmsSimSubscriptionId(): Int {
        val useSim2 = settingsRepository.getSetting(AppSetting.SEND_SMS_VIA_SIM_2).toBoolean()
        val simSlot = if (useSim2) 2 else 1

        return resolveSubscriptionId(simSlot)
            ?: throw Exception("No valid SIM card detected in Slot $simSlot. Please insert a SIM card then try again.")
    }

    fun getSubscriptionIdForSimSlot(simSlot: Int): Int? {
        return simCardService.getSimForSlot(simSlot)?.subscriptionId
    }

    @SuppressLint("MissingPermission")
    suspend fun getUssdPhoneAccountHandle(preferredSlot: Int? = null): PhoneAccountHandle {
        val simSlot = preferredSlot ?: ussdSimSlotFromSettings()

        return getPhoneAccountHandleForSimSlot(simSlot)
            ?: throw Exception("Could not get AccountHandle to run USSD")
    }

    private suspend fun ussdSimSlotFromSettings(): Int {
        val useSim2 = settingsRepository.getSetting(AppSetting.DIAL_USSD_VIA_SIM_2).toBoolean()
        return if (useSim2) 2 else 1
    }

    @SuppressLint("MissingPermission")
    private fun getPhoneAccountHandleForSimSlot(simSlot: Int): PhoneAccountHandle? {
        val telecomManager = context.getSystemService(Context.TELECOM_SERVICE) as TelecomManager
        val subscriptionInfo = findSubscriptionInfo(simSlot) ?: return null

        val phoneAccountHandles = telecomManager.callCapablePhoneAccounts
        return phoneAccountHandles.firstOrNull { it.id.contains(subscriptionInfo.iccId) }
    }

    fun getSlotFromSubId(subId: Int): Int {
        try {
            val sm =
                context.getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE) as SubscriptionManager

            val subscriptions = sm.activeSubscriptionInfoList ?: return -1
            for (s in subscriptions) {
                if (s.subscriptionId == subId) {
                    return s.simSlotIndex
                }
            }
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
        return -1
    }

    private fun resolveSubscriptionId(preferredSlot: Int): Int? {
        return simCardService.getSimForSlot(preferredSlot)?.subscriptionId
            ?: simCardService.getAvailableSims().singleOrNull()?.subscriptionId
    }

    @SuppressLint("MissingPermission")
    private fun findSubscriptionInfo(preferredSlot: Int): SubscriptionInfo? {
        val subscriptionManager =
            context.getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE) as SubscriptionManager
        val subscriptions = subscriptionManager.activeSubscriptionInfoList ?: return null
        val preferredIndex = preferredSlot - 1
        return subscriptions.firstOrNull { it.simSlotIndex == preferredIndex }
            ?: subscriptions.singleOrNull()
    }
}
