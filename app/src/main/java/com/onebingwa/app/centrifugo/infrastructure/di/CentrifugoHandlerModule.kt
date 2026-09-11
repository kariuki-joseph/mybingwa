package com.onebingwa.app.centrifugo.infrastructure.di

import com.onebingwa.app.centrifugo.domain.handler.PrioritizedCommandHandler
import com.onebingwa.app.centrifugo.infrastructure.adapter.command.AirtimeBalanceCommandHandler
import com.onebingwa.app.centrifugo.infrastructure.adapter.command.OfferRunCommandHandler
import com.onebingwa.app.centrifugo.infrastructure.adapter.command.ProcessTransactionCommandHandler
import com.onebingwa.app.centrifugo.infrastructure.adapter.command.SendMoneyCommandHandler
import com.onebingwa.app.centrifugo.infrastructure.adapter.command.SendSmsCommandHandler
import com.onebingwa.app.centrifugo.infrastructure.adapter.command.SuccessPatternsSyncCommandHandler
import com.onebingwa.app.centrifugo.infrastructure.adapter.command.UssdCommandHandler
import com.onebingwa.app.centrifugo.infrastructure.adapter.command.UssdRunCommandHandler
import com.onebingwa.app.centrifugo.infrastructure.adapter.command.OffersSyncCommandHandler
import com.onebingwa.app.centrifugo.infrastructure.adapter.command.UpdateNameCommandHandler
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
abstract class CentrifugoHandlerModule {

    @Binds
    @IntoSet
    abstract fun bindUssdCommandHandler(
        handler: UssdCommandHandler,
    ): PrioritizedCommandHandler

    @Binds
    @IntoSet
    abstract fun bindUssdRunCommandHandler(
        handler: UssdRunCommandHandler,
    ): PrioritizedCommandHandler

    @Binds
    @IntoSet
    abstract fun bindOfferRunCommandHandler(
        handler: OfferRunCommandHandler,
    ): PrioritizedCommandHandler

    @Binds
    @IntoSet
    abstract fun bindSendMoneyCommandHandler(
        handler: SendMoneyCommandHandler,
    ): PrioritizedCommandHandler

    @Binds
    @IntoSet
    abstract fun bindSendSmsCommandHandler(
        handler: SendSmsCommandHandler,
    ): PrioritizedCommandHandler

    @Binds
    @IntoSet
    abstract fun bindProcessTransactionCommandHandler(
        handler: ProcessTransactionCommandHandler,
    ): PrioritizedCommandHandler

    @Binds
    @IntoSet
    abstract fun bindSuccessPatternsSyncCommandHandler(
        handler: SuccessPatternsSyncCommandHandler,
    ): PrioritizedCommandHandler

    @Binds
    @IntoSet
    abstract fun bindOffersSyncCommandHandler(
        handler: OffersSyncCommandHandler,
    ): PrioritizedCommandHandler

    @Binds
    @IntoSet
    abstract fun bindUpdateNameCommandHandler(
        handler: UpdateNameCommandHandler,
    ): PrioritizedCommandHandler

    @Binds
    @IntoSet
    abstract fun bindAirtimeBalanceCommandHandler(
        handler: AirtimeBalanceCommandHandler,
    ): PrioritizedCommandHandler
}
