package com.onebingwa.app.airtime.domain.repository

interface BalanceRepository {
    fun getAirtimeBalance(): String
    suspend fun updateFromMessage(balanceText: String)
    suspend fun refreshAirtimeBalance()
}
