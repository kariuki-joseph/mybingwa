package com.example.bingwahybrid.infrastructure.sms.di

import com.example.bingwahybrid.domain.sms.handler.PrioritizedSmsHandler
import com.example.bingwahybrid.infrastructure.sms.handlers.AirtimeSmsHandler
import com.example.bingwahybrid.infrastructure.sms.handlers.BingwaSokoniCommissionSmsHandler
import com.example.bingwahybrid.infrastructure.sms.handlers.EngageBotSmsHandler
import com.example.bingwahybrid.infrastructure.sms.handlers.EngageBotTopUpSmsHandler
import com.example.bingwahybrid.infrastructure.sms.handlers.DefaultSmsHandler
import com.example.bingwahybrid.infrastructure.sms.handlers.OfferCompletionSmsHandler
import com.example.bingwahybrid.infrastructure.sms.handlers.UnmaskedTransactionHandler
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
    abstract fun bindEngageBotTopUpSmsHandler(
        handler: EngageBotTopUpSmsHandler
    ): PrioritizedSmsHandler

    @Binds
    @IntoSet
    abstract fun bindEngageBotSmsHandler(
        handler: EngageBotSmsHandler
    ): PrioritizedSmsHandler

    @Binds
    @IntoSet
    abstract fun bindDefaultTransactionHandler(
        handler: DefaultSmsHandler
    ): PrioritizedSmsHandler

    @Binds
    @IntoSet
    abstract fun bindBingwaSokoniCommissionSmsHandler(
        handler: BingwaSokoniCommissionSmsHandler
    ): PrioritizedSmsHandler

    @Binds
    @IntoSet
    abstract fun bindAirtimeSmsHandler(
        handler: AirtimeSmsHandler
    ): PrioritizedSmsHandler

    @Binds
    @IntoSet
    abstract fun bindOfferCompletionSmsHandler(
        handler: OfferCompletionSmsHandler
    ): PrioritizedSmsHandler

    @Binds
    @IntoSet
    abstract fun bindUnmaskedTransactionHandler(
        handler: UnmaskedTransactionHandler
    ): PrioritizedSmsHandler
}