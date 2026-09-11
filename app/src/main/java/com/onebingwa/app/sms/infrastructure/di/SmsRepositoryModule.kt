package com.onebingwa.app.sms.infrastructure.di

import com.onebingwa.app.sms.infrastructure.repository.InMemoryReceivedSmsCache
import com.onebingwa.app.sms.domain.repository.ReceivedSmsCache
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