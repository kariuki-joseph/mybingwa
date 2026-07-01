package com.example.bingwahybrid.domain.featureflags

import kotlinx.coroutines.flow.Flow

interface FeatureFlags {
    val isOfferActionsEnabled: Flow<Boolean>
    val isSubscriptionFreePassEnabled: Flow<Boolean>
    val isAutoTopUpEnabled: Flow<Boolean>
    val isCustomStrictModeEnabled: Flow<Boolean>
    val isSmsCacheEnabled: Flow<Boolean>
}