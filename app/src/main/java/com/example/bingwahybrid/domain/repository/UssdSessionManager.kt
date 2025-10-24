package com.example.bingwahybrid.domain.repository

import com.example.bingwahybrid.domain.enums.UssdSessionState
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.flow.StateFlow

interface UssdSessionManager {
    val sessionStateFlow: StateFlow<UssdSessionState?>
    fun isSessionActive(): Boolean
    fun waitForCompletion(): Deferred<UssdSessionState>
    fun completeSession(state: UssdSessionState)
    fun resetSession()
}
