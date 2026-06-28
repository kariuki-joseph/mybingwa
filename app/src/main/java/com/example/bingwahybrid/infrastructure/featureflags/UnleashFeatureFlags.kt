package com.example.bingwahybrid.infrastructure.featureflags

import com.example.bingwahybrid.domain.auth.repository.AuthRepository
import com.example.bingwahybrid.domain.featureflags.FeatureFlags
import io.getunleash.android.Unleash
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UnleashFeatureFlags @Inject constructor(
    private val authRepository: AuthRepository,
    private val unleash: Unleash,
) : FeatureFlags {
    override val isOfferActionsEnabled: Flow<Boolean> = flowOf(true)

    override val isSubscriptionFreePassEnabled: Flow<Boolean> =
        authRepository.currentUserGroups.map { "devs" in it }

    override val isAutoTopUpEnabled: Flow<Boolean> = unleash.observeFeatureFlag(AUTO_TOP_UP)

    companion object {
        const val AUTO_TOP_UP = "hybrid.auto-top-up"
    }
}