package com.example.bingwahybrid.domain.repository

import com.example.bingwahybrid.domain.model.SiteLinkAccountType
import java.util.UUID

interface PrefsRepository {

    suspend fun setOnBoardingCompleted()

    suspend fun isOnBoardingCompleted(): Boolean

    suspend fun setUssdSimSlot(slot: Int)

    suspend fun getUssdSimSlot(): Int

    suspend fun addPaymentsSimSlot(slot: Int)

    suspend fun getPaymentsSimSlots(): List<Int>

    suspend fun setAppActive(isActive: Boolean)

    fun isAppActive(): Boolean

    suspend fun getAgentId(): UUID?

    suspend fun saveAgentId(agentId: UUID?)

    suspend fun savePin(pin: String?)

    suspend fun getPin(): String
//
//    suspend fun getAirtimeBalance(): Int

    suspend fun isAccountSuspended(): Boolean

    suspend fun isUserLoggedIn(): Boolean
    fun getAccessToken(): String
    suspend fun saveAccessToken(token: String)

    suspend fun getSiteLinkUrl(): String
    suspend fun setSiteLinkUrl(url: String)
    suspend fun getSiteLinkName(): String
    suspend fun setSiteLinkName(siteName: String)
    suspend fun getSiteLinkAccountNumber(): String
    suspend fun setSiteLinkAccountNumber(accountNumber: String)
    suspend fun getSiteLinkAccountType(): SiteLinkAccountType
    suspend fun setSiteLinkAccountType(accountType: SiteLinkAccountType)

    suspend fun getMaxUssdRetries(): Int
    suspend fun getUssdRetriesForTransaction(transactionId: UUID): Int
    suspend fun incrementUssdRetriesForTransaction(transactionId: UUID)
}