package com.example.bingwahybrid.testutil.di

import com.example.bingwahybrid.infrastructure.featureflags.di.UnleashModule
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import io.getunleash.android.Unleash
import io.mockk.mockk
import javax.inject.Singleton

@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [UnleashModule::class],
)
object TestInfrastructureModule {

    @Provides
    @Singleton
    fun provideUnleash(): Unleash = mockk(relaxed = true)
}
