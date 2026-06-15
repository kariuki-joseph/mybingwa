package com.example.bingwahybrid.infrastructure.featureflags

import com.example.bingwahybrid.domain.featureflags.FeatureFlags
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UnleashFeatureFlags @Inject constructor() : FeatureFlags {
    override val isOfferActionsEnabled: Flow<Boolean> = flowOf(true)
}
