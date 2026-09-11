package com.onebingwa.app.transactions.ussd.domain.repository

import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.transactions.ussd.domain.enums.UssdSessionState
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