package com.example.bingwahybrid.infrastructure.featureflags.di

import com.example.bingwahybrid.domain.featureflags.FeatureFlags
import com.example.bingwahybrid.infrastructure.featureflags.LocalAuthFeatureFlags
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
    abstract fun bindFeatureFlags(impl: LocalAuthFeatureFlags): FeatureFlags

}