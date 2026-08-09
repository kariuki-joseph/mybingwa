package com.onebingwa.app.centrifugo.infrastructure.di

import com.onebingwa.app.centrifugo.domain.handler.PrioritizedCommandHandler
import com.onebingwa.app.centrifugo.infrastructure.adapter.command.UssdCommandHandler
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
}
