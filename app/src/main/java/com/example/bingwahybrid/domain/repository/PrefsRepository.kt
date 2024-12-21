package com.example.bingwahybrid.domain.repository

import com.example.bingwahybrid.data.enums.SimCard
import com.example.bingwahybrid.domain.model.AppSetting
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID

interface PrefsRepository {
    val isAppActive: StateFlow<Boolean>

    suspend fun saveSetting(setting: AppSetting, value: String)
    suspend fun getSetting(setting: AppSetting): String
    suspend fun deleteSetting(setting: AppSetting)

    suspend fun setOnBoardingCompleted()

    suspend fun isOnBoardingCompleted(): Boolean

    suspend fun setUssdSimCard(simCard: SimCard)

    suspend fun getUssdSimCard(): SimCard

    suspend fun setPaymentSimCards(simCards: List<SimCard>)

    suspend fun getPaymentsSimCards(): List<SimCard>

    suspend fun setAppActive(isActive: Boolean)

    fun isAppActive(): Boolean

    suspend fun getAgentId(): UUID?

    suspend fun saveAgentId(agentId: UUID?)

    suspend fun savePin(pin: String?)
    suspend fun getPin(): String
    suspend fun isAccountSuspended(): Boolean
    suspend fun isUserLoggedIn(): Boolean
    fun getAccessToken(): String
    suspend fun saveAccessToken(token: String)
    suspend fun getMaxUssdRetries(): Int
    suspend fun getUssdRetriesForTransaction(transactionId: UUID): Int
    suspend fun incrementUssdRetriesForTransaction(transactionId: UUID)
}