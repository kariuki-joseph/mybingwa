package com.example.bingwahybrid.domain.featureflags

import com.example.bingwahybrid.domain.auth.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FeatureFlags @Inject constructor(
    authRepository: AuthRepository
) {
    val isBetaTester: Flow<Boolean> = authRepository.currentUserGroups.map { "beta-testers" in it }

    val isDevUser: Flow<Boolean> = authRepository.currentUserGroups.map { "devs" in it }
}