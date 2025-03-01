package com.example.bingwahybrid.domain.repository

import com.example.bingwahybrid.domain.enums.LoadingState
import kotlinx.coroutines.flow.StateFlow

interface BalanceRepository {
    fun getAirtimeBalance(): StateFlow<String>
    fun getLoadingState(): StateFlow<LoadingState>
    fun getTotalTransactedToday(): StateFlow<String>
    suspend fun refreshAirtimeBalance()
    suspend fun incrementTransactedToday(amount: Double)
}