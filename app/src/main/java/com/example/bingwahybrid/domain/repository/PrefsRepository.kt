package com.example.bingwahybrid.domain.repository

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
    suspend fun setSiteLinkName(name: String)
    suspend fun getSiteLinkPhone(): String
    suspend fun setSiteLinkPhone(phone: String)
    suspend fun getSiteLinkTill(): String
    suspend fun setSiteLinkTill(till: String)

    suspend fun getMaxUssdRetries(): Int
    suspend fun getUssdRetriesForTransaction(transactionId: UUID): Int
    suspend fun incrementUssdRetriesForTransaction(transactionId: UUID)
}