package com.onebingwa.app.commands.infrastructure.di

import com.onebingwa.app.commands.application.ports.inbound.ReceiveCommand
import com.onebingwa.app.commands.application.ports.outbound.CommandAckPort
import com.onebingwa.app.commands.application.service.ReceiveCommandHandler
import com.onebingwa.app.commands.infrastructure.adapters.outbound.CompositeCommandAckAdapter
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CommandsModule {

    @Binds
    @Singleton
    abstract fun bindReceiveCommand(impl: ReceiveCommandHandler): ReceiveCommand

    @Binds
    @Singleton
    abstract fun bindCommandAckPort(impl: CompositeCommandAckAdapter): CommandAckPort
}