package com.example.bingwahybrid.data.sms.di

import com.example.bingwahybrid.data.sms.repository.InMemoryReceivedSmsCache
import com.example.bingwahybrid.domain.sms.repository.ReceivedSmsCache
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SmsRepositoryModule {
    
    @Singleton
    @Binds
    abstract fun provideProcessedSmsCache(
        impl: InMemoryReceivedSmsCache
    ): ReceivedSmsCache
}