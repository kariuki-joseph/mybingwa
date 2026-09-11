package com.onebingwa.app.sms.domain.dispatcher

import com.onebingwa.app.featureflags.domain.FeatureFlags
import com.onebingwa.app.sms.domain.handler.PrioritizedSmsHandler
import com.onebingwa.app.sms.domain.model.SmsContext
import com.onebingwa.app.sms.domain.repository.ReceivedSmsCache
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