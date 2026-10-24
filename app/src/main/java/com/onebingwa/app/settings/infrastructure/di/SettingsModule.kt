package com.onebingwa.app.settings.infrastructure.di

import com.onebingwa.app.settings.domain.repository.AccessibilitySettingsRepository
import com.onebingwa.app.settings.domain.repository.SettingsRepository
import com.onebingwa.app.settings.infrastructure.repository.AccessibilitySettingsRepositoryImpl
import com.onebingwa.app.settings.infrastructure.repository.SettingsRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SettingsModule {
    @Singleton
    @Binds
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository

    @Singleton
    @Binds
    abstract fun bindAccessibilityRepository(impl: AccessibilitySettingsRepositoryImpl): AccessibilitySettingsRepository
}