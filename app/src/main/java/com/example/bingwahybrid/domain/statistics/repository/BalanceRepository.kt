package com.example.bingwahybrid.domain.statistics.repository

import com.example.bingwahybrid.domain.enums.LoadingState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface BalanceRepository {
    val loadingState: Flow<LoadingState>
    fun getAirtimeBalance(): StateFlow<String>
    suspend fun parseAndUpdateAirtimeBalance(balanceText: String)
    fun getTotalTransactedToday(): StateFlow<String>
    suspend fun refreshAirtimeBalance(): String
    suspend fun incrementTransactedToday(amount: Double)
}