package com.onebingwa.app.infrastructure.featureflags.di

import com.onebingwa.app.domain.featureflags.FeatureFlags
import com.onebingwa.app.infrastructure.featureflags.UnleashFeatureFlags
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