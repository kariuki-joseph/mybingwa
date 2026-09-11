package com.onebingwa.app.testutil.di

import com.onebingwa.app.featureflags.infrastructure.di.UnleashModule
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
