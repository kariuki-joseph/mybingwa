package com.example.bingwahybrid.infrastructure.featureflags

import com.example.bingwahybrid.domain.auth.repository.AuthRepository
import com.example.bingwahybrid.domain.featureflags.FeatureFlags
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UnleashFeatureFlags @Inject constructor(
    private val authRepository: AuthRepository
) : FeatureFlags {
    override val isOfferActionsEnabled: Flow<Boolean> = flowOf(true)
    override val isSubscriptionFreePassEnabled: Flow<Boolean> = authRepository.currentUserGroups.map { "devs" in it }
}
