package com.onebingwa.app.airtime.infrastructure.di

import com.onebingwa.app.airtime.infrastructure.adapters.inbound.websocket.AirtimeBalanceCommandHandler
import com.onebingwa.app.commandcentre.domain.handler.PrioritizedCommandHandler
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
abstract class AirtimeModule {

    @Binds
    @IntoSet
    abstract fun bindAirtimeBalanceCommandHandler(
        handler: AirtimeBalanceCommandHandler,
    ): PrioritizedCommandHandler
}
