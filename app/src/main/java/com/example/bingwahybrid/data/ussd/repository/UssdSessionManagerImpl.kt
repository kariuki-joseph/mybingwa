package com.example.bingwahybrid.data.ussd.repository

import com.example.bingwahybrid.domain.ussd.enums.UssdSessionState
import com.example.bingwahybrid.domain.ussd.repository.UssdSessionManager
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UssdSessionManagerImpl @Inject constructor() : UssdSessionManager {
    private var sessionCompletion = CompletableDeferred<UssdSessionState>()

    private val _sessionStateFlow = MutableStateFlow<UssdSessionState?>(null)
    override val sessionStateFlow: StateFlow<UssdSessionState?> = _sessionStateFlow

    override fun isSessionActive(): Boolean {
        return !sessionCompletion.isCompleted
    }

    override fun waitForCompletion(): Deferred<UssdSessionState> = sessionCompletion

    override fun completeSession(state: UssdSessionState) {
        if (!sessionCompletion.isCompleted) {
            sessionCompletion.complete(state)
            _sessionStateFlow.value = state
        }
    }

    override fun resetSession() {
        if (sessionCompletion.isCompleted) {
            sessionCompletion = CompletableDeferred()
        }
        _sessionStateFlow.value = null
    }
}