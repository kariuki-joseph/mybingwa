package com.onebingwa.app.featureflags.infrastructure.di

import com.onebingwa.app.featureflags.domain.FeatureFlags
import com.onebingwa.app.featureflags.infrastructure.UnleashFeatureFlags
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class FeatureFlagsModule {

    @Binds
    @Singleton
    abstract fun bindFeatureFlags(impl: UnleashFeatureFlags): FeatureFlags
}