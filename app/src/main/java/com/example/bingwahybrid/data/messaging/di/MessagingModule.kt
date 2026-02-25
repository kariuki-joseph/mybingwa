package com.example.bingwahybrid.data.messaging.di

import com.example.bingwahybrid.data.messaging.repository.FcmMessagingRepository
import com.example.bingwahybrid.domain.messaging.repository.MessagingRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class MessagingModule {
    @Binds
    @Singleton
    abstract fun bindMessagingRepository(
        impl: FcmMessagingRepository
    ): MessagingRepository
}