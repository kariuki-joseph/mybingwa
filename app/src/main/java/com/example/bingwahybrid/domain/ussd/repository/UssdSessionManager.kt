package com.example.bingwahybrid.domain.ussd.repository

import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.ussd.enums.UssdSessionState
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.flow.StateFlow

interface UssdSessionManager {
    val sessionStateFlow: StateFlow<UssdSessionState?>
    fun isSessionActive(): Boolean
    fun waitForCompletion(): Deferred<UssdSessionState>
    fun completeSession(state: UssdSessionState)
    fun resetSession()
    fun setCurrentTransaction(transaction: Transaction?)
    fun getCurrentTransaction(): Transaction?
}