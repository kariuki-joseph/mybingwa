package com.onebingwa.app.airtime.domain.repository

import com.onebingwa.app.domain.enums.LoadingState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface BalanceRepository {
    val loadingState: Flow<LoadingState>
    fun getAirtimeBalance(): StateFlow<String>
    suspend fun parseAndUpdateAirtimeBalance(balanceText: String)
    suspend fun refreshAirtimeBalance(): String
}
