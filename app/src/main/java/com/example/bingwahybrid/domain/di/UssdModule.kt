package com.example.bingwahybrid.domain.di

import com.example.bingwahybrid.data.ussd.repository.UssdSessionManagerImpl
import com.example.bingwahybrid.domain.ussd.repository.UssdSessionManager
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
}