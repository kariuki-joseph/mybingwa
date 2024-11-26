package com.example.bingwahybrid.data.repository

import com.example.bingwahybrid.data.local.dao.PrefsDao
import com.example.bingwahybrid.data.enums.PrefKey
import com.example.bingwahybrid.data.local.entity.PrefEntity
import com.example.bingwahybrid.data.local.preferences.SharedPrefsManager
import com.example.bingwahybrid.domain.model.SiteLinkAccountType
import com.example.bingwahybrid.domain.repository.PrefsRepository
import com.example.bingwahybrid.domain.utils.Constants
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PrefsRepositoryImpl @Inject constructor(
    private val sharedPrefsManager: SharedPrefsManager,
    private val prefsDao: PrefsDao,
) : PrefsRepository {

    override suspend fun setOnBoardingCompleted() {
        sharedPrefsManager.set<Boolean>(PrefKey.ONBOARDING_COMPLETE.name, true)
    }

    override suspend fun isOnBoardingCompleted(): Boolean {
        return sharedPrefsManager.get<Boolean>(PrefKey.ONBOARDING_COMPLETE.name, false)
    }

    override suspend fun setUssdSimSlot(slot: Int) {
        sharedPrefsManager.set<Int>(PrefKey.USSD_SIM_SLOT.name, slot)
    }

    override suspend fun getUssdSimSlot(): Int {
        return sharedPrefsManager.get<Int>(PrefKey.USSD_SIM_SLOT.name, 1)
    }

    override suspend fun addPaymentsSimSlot(slot: Int) {
        val slots = getPaymentsSimSlots().toMutableList()
        if (!slots.contains(slot)) {
            slots.add(slot)
            sharedPrefsManager.set<String>(PrefKey.PAYMENTS_SIM_SLOTS.name, slots.joinToString(","))
        }
    }

    override suspend fun getPaymentsSimSlots(): List<Int> {
        val slotsString = sharedPrefsManager.get<String>(PrefKey.PAYMENTS_SIM_SLOTS.name, "")
        return if (slotsString.isEmpty()) {
            emptyList()
        } else {
            slotsString.split(",").map { it.toInt() }
        }
    }

    override suspend fun setAppActive(isActive: Boolean) {
        sharedPrefsManager.set(PrefKey.APP_ACTIVE.name, isActive)
    }

    override fun isAppActive(): Boolean {
        return sharedPrefsManager.get(PrefKey.APP_ACTIVE.name, false)
    }

    override suspend fun getAgentId(): UUID? {
        val agentId = sharedPrefsManager.get(Constants.KEY_AGENT_ID, "")
        if (agentId.isEmpty()) return null
        return UUID.fromString(agentId)
    }

    override suspend fun saveAgentId(agentId: UUID?) {
        sharedPrefsManager.set(Constants.KEY_AGENT_ID, agentId?.toString() ?: "")
    }

    override suspend fun savePin(pin: String?) {
        sharedPrefsManager.set(Constants.KEY_LOGIN_PIN, pin ?: "")
    }

    override suspend fun getPin(): String {
        return sharedPrefsManager.get(Constants.KEY_LOGIN_PIN, "")
    }


    override suspend fun isAccountSuspended(): Boolean {
        val pref = prefsDao.getSetting(Constants.SETTING_IS_ACCOUNT_SUSPENDED)
        return pref?.value?.toBoolean() ?: false
    }

    override suspend fun isUserLoggedIn(): Boolean {
        val isLoggedIn = sharedPrefsManager.get(Constants.SETTING_IS_USER_LOGGED_IN, false)
        return isLoggedIn
    }

    override fun getAccessToken(): String {
        return sharedPrefsManager.get(Constants.KEY_ACCESS_TOKEN, "")
    }

    override suspend fun saveAccessToken(token: String) {
        CoroutineScope(Dispatchers.IO).launch {
            sharedPrefsManager.set(Constants.KEY_ACCESS_TOKEN, token)
        }
    }

    override suspend fun getSiteLinkUrl(): String {
        return sharedPrefsManager.get(Constants.KEY_SITE_LINK_URL, "")
    }

    override suspend fun setSiteLinkUrl(url: String) {
        CoroutineScope(Dispatchers.IO).launch {
            sharedPrefsManager.set(Constants.KEY_SITE_LINK_URL, url)
        }
    }

    override suspend fun getSiteLinkName(): String {
        return sharedPrefsManager.get(Constants.KEY_SITE_LINK_NAME, "")
    }

    override suspend fun setSiteLinkName(siteName: String) {
        CoroutineScope(Dispatchers.IO).launch {
            sharedPrefsManager.set(Constants.KEY_SITE_LINK_NAME, siteName)
        }
    }

    override suspend fun getSiteLinkAccountNumber(): String {
        return sharedPrefsManager.get(Constants.KEY_SITE_LINK_ACCOUNT_NUMBER, "")
    }

    override suspend fun setSiteLinkAccountNumber(accountNumber: String) {
        CoroutineScope(Dispatchers.IO).launch {
            sharedPrefsManager.set(Constants.KEY_SITE_LINK_ACCOUNT_NUMBER, accountNumber)
        }
    }

    override suspend fun getSiteLinkAccountType(): SiteLinkAccountType {
        val accountType =  sharedPrefsManager.get(Constants.KEY_SITE_LINK_ACCOUNT_TYPE, SiteLinkAccountType.TILL.name)
        return SiteLinkAccountType.valueOf(accountType)
    }

    override suspend fun setSiteLinkAccountType(accountType: SiteLinkAccountType) {
        CoroutineScope(Dispatchers.IO).launch {
            sharedPrefsManager.set(Constants.KEY_SITE_LINK_ACCOUNT_TYPE, accountType.name)
        }
    }

    override suspend fun getMaxUssdRetries(): Int {
        val pref = prefsDao.getSetting(Constants.KEY_MAX_USSD_RETRIES)
        return pref?.value?.toInt() ?: 3
    }

    override suspend fun getUssdRetriesForTransaction(transactionId: UUID): Int {
        val key = "${Constants.KEY_MAX_USSD_RETRIES}:$transactionId"
        val pref = prefsDao.getSetting(key)
        return pref?.value?.toInt() ?: 0
    }

    override suspend fun incrementUssdRetriesForTransaction(transactionId: UUID) {
        val currentRetries = this.getUssdRetriesForTransaction(transactionId)
        val key = "${Constants.KEY_MAX_USSD_RETRIES}:$transactionId"
        val pref = PrefEntity(key, "${currentRetries + 1}")
        prefsDao.insert(pref)
    }
}