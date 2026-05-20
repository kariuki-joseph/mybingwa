package com.example.bingwahybrid.infrastructure.featureflags

import com.example.bingwahybrid.domain.auth.repository.AuthRepository
import com.example.bingwahybrid.domain.featureflags.FeatureFlags
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class LocalAuthFeatureFlags @Inject constructor(
    private val authRepository: AuthRepository
) : FeatureFlags {
    override val isOfferActionsEnabled: Flow<Boolean> =
        authRepository.currentUserGroups.map { "beata-testers" in it || "devs" in it }

}