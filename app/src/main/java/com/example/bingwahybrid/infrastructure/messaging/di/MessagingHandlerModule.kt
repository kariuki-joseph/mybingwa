package com.example.bingwahybrid.infrastructure.messaging.di

import com.example.bingwahybrid.infrastructure.messaging.handlers.SocketReconnectHandler
import com.example.bingwahybrid.infrastructure.messaging.handlers.TransactionReceivedHandler
import com.example.bingwahybrid.infrastructure.messaging.handlers.contract.FcmMessageHandler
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
    abstract fun bindSocketReconnectionHandler(
        handler: SocketReconnectHandler
    ): FcmMessageHandler

    @Binds
    @IntoSet
    @Singleton
    abstract fun bindTransactionReceivedHandler(
        handler: TransactionReceivedHandler
    ): FcmMessageHandler
}
