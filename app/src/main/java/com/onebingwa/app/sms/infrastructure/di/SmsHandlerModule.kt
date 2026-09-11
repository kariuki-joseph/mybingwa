package com.onebingwa.app.sms.infrastructure.di

import com.onebingwa.app.sms.domain.handler.PrioritizedSmsHandler
import com.onebingwa.app.sms.infrastructure.handlers.AirtimeSmsHandler
import com.onebingwa.app.sms.infrastructure.handlers.BingwaSokoniCommissionSmsHandler
import com.onebingwa.app.sms.infrastructure.handlers.EngageBotSmsHandler
import com.onebingwa.app.sms.infrastructure.handlers.EngageBotTopUpSmsHandler
import com.onebingwa.app.sms.infrastructure.handlers.DefaultSmsHandler
import com.onebingwa.app.sms.infrastructure.handlers.StrictModeSmsHandler
import com.onebingwa.app.sms.infrastructure.handlers.UnmaskedTransactionHandler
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

//    @Binds
//    @IntoSet
//    abstract fun bindBingwaSokoniCommissionSmsHandler(
//        handler: BingwaSokoniCommissionSmsHandler
//    ): PrioritizedSmsHandler

    @Binds
    @IntoSet
    abstract fun bindAirtimeSmsHandler(
        handler: AirtimeSmsHandler
    ): PrioritizedSmsHandler

    @Binds
    @IntoSet
    abstract fun bindStrictModeSmsHandler(
        handler: StrictModeSmsHandler
    ): PrioritizedSmsHandler

    @Binds
    @IntoSet
    abstract fun bindUnmaskedTransactionHandler(
        handler: UnmaskedTransactionHandler
    ): PrioritizedSmsHandler
}