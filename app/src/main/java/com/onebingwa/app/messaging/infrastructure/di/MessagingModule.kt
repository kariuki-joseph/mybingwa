package com.onebingwa.app.messaging.infrastructure.di

import com.onebingwa.app.commands.domain.handler.PrioritizedCommandHandler
import com.onebingwa.app.messaging.domain.repository.MessagingRepository
import com.onebingwa.app.messaging.infrastructure.adapters.inbound.websocket.SendSmsCommandHandler
import com.onebingwa.app.messaging.infrastructure.repository.FcmMessagingRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class MessagingModule {
    @Binds
    @Singleton
    abstract fun bindMessagingRepository(
        impl: FcmMessagingRepository,
    ): MessagingRepository

    @Binds
    @IntoSet
    abstract fun bindSendSmsCommandHandler(
        handler: SendSmsCommandHandler,
    ): PrioritizedCommandHandler
}
