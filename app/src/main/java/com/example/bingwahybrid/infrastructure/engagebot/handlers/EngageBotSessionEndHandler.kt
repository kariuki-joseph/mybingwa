package com.example.bingwahybrid.infrastructure.engagebot.handlers

import android.content.Context
import android.util.Log
import com.example.bingwahybrid.domain.engagebot.eventhandler.OnEngageBotSessionEnd
import com.example.bingwahybrid.infrastructure.engagebot.workers.managers.EngageBotTimeoutWorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.UUID
import javax.inject.Inject

private const val TAG = "EngageBotSessionEndHandler"

class EngageBotSessionEndHandler @Inject constructor(
    @ApplicationContext private val context: Context
) : OnEngageBotSessionEnd {
    override suspend fun onSessionEnd(transactionId: UUID) {
        try {
            EngageBotTimeoutWorkManager.cancelTimeoutWorker(context, transactionId)
        } catch (e: Exception) {
            Log.e(TAG, "Error canceling timeout worker: ${e.message}", e)
        }
    }
}

