package com.onebingwa.app.featureflags.infrastructure

import com.onebingwa.app.featureflags.domain.FeatureFlags
import com.onebingwa.app.worker.application.ports.outbound.WorkerCredentialPort
import io.getunleash.android.Unleash
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UnleashFeatureFlags @Inject constructor(
    private val workerCredentials: WorkerCredentialPort,
    private val unleash: Unleash,
) : FeatureFlags {
    override val isOfferActionsEnabled: Flow<Boolean> = flowOf(true)

    override val isSubscriptionFreePassEnabled: Flow<Boolean> =
        workerCredentials.observeMemberships().map { memberships ->
            memberships.toList().any { it.namespace.contains("devs", ignoreCase = true) }
        }

    override val isAutoTopUpEnabled: Flow<Boolean> = unleash.observeFeatureFlag(AUTO_TOP_UP)

    override val isCustomStrictModeEnabled: Flow<Boolean> =
        unleash.observeFeatureFlag(CUSTOM_STRICT_MODE)

    override val isSmsCacheEnabled: Flow<Boolean>
        get() = unleash.observeFeatureFlag(SMS_CACHE)

    companion object {
        const val AUTO_TOP_UP = "hybrid.auto-top-up"
        const val CUSTOM_STRICT_MODE = "hybrid.custom-strict-mode"
        const val SMS_CACHE = "hybrid.sms-cache"
    }
}
