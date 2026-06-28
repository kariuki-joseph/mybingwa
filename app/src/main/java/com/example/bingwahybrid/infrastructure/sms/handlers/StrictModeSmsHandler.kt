package com.example.bingwahybrid.infrastructure.sms.handlers

import android.util.Log
import com.example.bingwahybrid.domain.featureflags.FeatureFlags
import com.example.bingwahybrid.domain.sms.handler.PrioritizedSmsHandler
import com.example.bingwahybrid.domain.sms.model.SmsContext
import com.example.bingwahybrid.domain.sms.usecases.FindMatchingAwaitingCommissionTransactionUseCase
import com.example.bingwahybrid.domain.usecase.MarkTransactionAsSuccessfulUseCase
import kotlinx.coroutines.flow.first
import javax.inject.Inject

private const val TAG = "StrictModeSmsHandler"

class StrictModeSmsHandler @Inject constructor(
    private val findMatchingAwaitingCommissionTransactionUseCase: FindMatchingAwaitingCommissionTransactionUseCase,
    private val markTransactionAsSuccessfulUseCase: MarkTransactionAsSuccessfulUseCase,
    private val featureFlags: FeatureFlags,
) : PrioritizedSmsHandler {
    override val priority: Int = 55

    override suspend fun canHandle(context: SmsContext): Boolean {
        if (context.isReplay) return false
        if (!featureFlags.isCustomStrictModeEnabled.first()) return false
        return findMatchingAwaitingCommissionTransactionUseCase(context.message) != null
    }

    override suspend fun handle(context: SmsContext) {
        if (context.isReplay) return
        if (!featureFlags.isCustomStrictModeEnabled.first()) return

        try {
            val transaction = findMatchingAwaitingCommissionTransactionUseCase(context.message) ?: return
            markTransactionAsSuccessfulUseCase(transaction, context.message)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to process strict mode completion message", e)
        }
    }
}
