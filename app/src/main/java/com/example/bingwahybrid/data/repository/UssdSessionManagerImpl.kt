package com.example.bingwahybrid.data.repository

import com.example.bingwahybrid.domain.enums.UssdSessionState
import com.example.bingwahybrid.domain.repository.UssdSessionManager
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Deferred
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UssdSessionManagerImpl @Inject constructor() : UssdSessionManager {
    private var sessionCompletion = CompletableDeferred<UssdSessionState>()

    override fun isSessionActive(): Boolean {
        return !sessionCompletion.isCompleted
    }
    override fun waitForCompletion(): Deferred<UssdSessionState> = sessionCompletion

    override fun completeSession(state: UssdSessionState) {
        if (!sessionCompletion.isCompleted) {
            sessionCompletion.complete(state)
        }
    }

    override fun resetSession() {
        if (sessionCompletion.isCompleted) {
            sessionCompletion = CompletableDeferred()
        }
    }
}
