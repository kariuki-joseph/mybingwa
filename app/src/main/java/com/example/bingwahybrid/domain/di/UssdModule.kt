package com.example.bingwahybrid.domain.di

import com.example.bingwahybrid.data.repository.AccessibilityRepositoryImpl
import com.example.bingwahybrid.data.repository.UssdSessionManagerImpl
import com.example.bingwahybrid.domain.repository.AccessibilityRepository
import com.example.bingwahybrid.domain.repository.UssdSessionManager
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class UssdModule {
    @Binds
    @Singleton
    abstract fun bindUssdSessionManager(
        impl: UssdSessionManagerImpl,
    ): UssdSessionManager

    @Binds
    @Singleton
    abstract fun bindAccessibilityRepository(
        impl: AccessibilityRepositoryImpl,
    ): AccessibilityRepository
}