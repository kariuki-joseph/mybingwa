package com.onebingwa.app.messaging.infrastructure.di

import com.onebingwa.app.messaging.infrastructure.repository.FcmMessagingRepository
import com.onebingwa.app.messaging.domain.repository.MessagingRepository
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