package com.example.bingwahybrid.data.di

import com.example.bingwahybrid.domain.sms.handler.PrioritizedSmsHandler
import com.example.bingwahybrid.infrastructure.sms.handler.EngageBotSmsHandler
import com.example.bingwahybrid.infrastructure.sms.handler.SmsTransactionHandler
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
abstract class SmsHandlerModule {

    @Binds
    @IntoSet
    abstract fun bindEngageBotSmsHandler(
        handler: EngageBotSmsHandler
    ): PrioritizedSmsHandler

    @Binds
    @IntoSet
    abstract fun bindSmsTransactionHandler(
        handler: SmsTransactionHandler
    ): PrioritizedSmsHandler
}