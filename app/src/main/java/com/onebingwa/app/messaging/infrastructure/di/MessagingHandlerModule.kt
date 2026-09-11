package com.onebingwa.app.messaging.infrastructure.di

import com.onebingwa.app.messaging.infrastructure.handlers.TransactionReceivedHandler
import com.onebingwa.app.messaging.infrastructure.handlers.contract.FcmMessageHandler
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class MessagingHandlerModule {

    @Binds
    @IntoSet
    @Singleton
    abstract fun bindTransactionReceivedHandler(
        handler: TransactionReceivedHandler
    ): FcmMessageHandler
}
