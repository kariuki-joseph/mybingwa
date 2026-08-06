package com.onebingwa.app.infrastructure.sms.handlers

import android.util.Log
import com.onebingwa.app.domain.featureflags.FeatureFlags
import com.onebingwa.app.domain.sms.handler.PrioritizedSmsHandler
import com.onebingwa.app.domain.sms.model.SmsContext
import com.onebingwa.app.domain.sms.usecases.FindMatchingAwaitingCommissionTransactionUseCase
import com.onebingwa.app.domain.transactions.usecases.MarkTransactionAsSuccessfulUseCase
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
        if (!featureFlags.isCustomStrictModeEnabled.first()) return false
        return findMatchingAwaitingCommissionTransactionUseCase(context.message) != null
    }

    override suspend fun handle(context: SmsContext) {
        if (!featureFlags.isCustomStrictModeEnabled.first()) return
        try {
            val transaction = findMatchingAwaitingCommissionTransactionUseCase(context.message) ?: return
            markTransactionAsSuccessfulUseCase(transaction, context.message)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to process strict mode completion message", e)
        }
    }
}
