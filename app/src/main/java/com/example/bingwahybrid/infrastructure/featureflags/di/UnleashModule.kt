package com.example.bingwahybrid.infrastructure.featureflags.di

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.getunleash.android.DefaultUnleash
import io.getunleash.android.Unleash
import io.getunleash.android.UnleashConfig
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object UnleashModule {
    @Provides
    @Singleton
    fun provideUnleash(@ApplicationContext context: Context): Unleash {
        val instance = DefaultUnleash(
            androidContext = context,
            unleashConfig = UnleashConfig.newBuilder(appName = "bingwahybrid-android")
                .proxyUrl("https://unleash.bingwahybrid.com/api/frontend/")
                .clientKey("default:production.7f7192f5632187bfbcc54d358cd086d8ac4d331c28d3e198052a2780")
                .build(),
        )
        instance.start()
        return instance
    }
}
