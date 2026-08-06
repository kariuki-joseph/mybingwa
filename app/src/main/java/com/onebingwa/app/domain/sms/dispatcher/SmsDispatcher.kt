package com.onebingwa.app.domain.sms.dispatcher

import com.onebingwa.app.domain.featureflags.FeatureFlags
import com.onebingwa.app.domain.sms.handler.PrioritizedSmsHandler
import com.onebingwa.app.domain.sms.model.SmsContext
import com.onebingwa.app.domain.sms.repository.ReceivedSmsCache
import kotlinx.coroutines.flow.first
import javax.inject.Inject

private const val TAG = "SmsDispatcher"

class SmsDispatcher @Inject constructor(
    handlers: Set<@JvmSuppressWildcards PrioritizedSmsHandler>,
    private val receivedSmsCache: ReceivedSmsCache,
    private val featureFlags: FeatureFlags
) {
    private val orderedHandlers = handlers.sortedByDescending { it.priority }

    suspend fun dispatch(context: SmsContext) {

        if (featureFlags.isSmsCacheEnabled.first()) {
            if (!receivedSmsCache.add(context.fingerprint)) return
        }

        for (handler in orderedHandlers) {
            val accepted = handler.canHandle(context)
            if (accepted) {
                handler.handle(context)
                return
            }
        }
    }
}