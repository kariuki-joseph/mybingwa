package com.onebingwa.app.commandcentre.infrastructure.di

import com.onebingwa.app.commandcentre.application.ports.inbound.ReceiveCommand
import com.onebingwa.app.commandcentre.application.ports.inbound.ReceiveEvent
import com.onebingwa.app.commandcentre.application.ports.outbound.CommandAckPort
import com.onebingwa.app.commandcentre.application.ports.outbound.EventAckPort
import com.onebingwa.app.commandcentre.application.service.ReceiveCommandHandler
import com.onebingwa.app.commandcentre.application.service.ReceiveEventHandler
import com.onebingwa.app.commandcentre.infrastructure.adapters.outbound.CompositeCommandAckAdapter
import com.onebingwa.app.commandcentre.infrastructure.adapters.outbound.CompositeEventAckAdapter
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
    abstract fun bindReceiveEvent(impl: ReceiveEventHandler): ReceiveEvent

    @Binds
    @Singleton
    abstract fun bindCommandAckPort(impl: CompositeCommandAckAdapter): CommandAckPort

    @Binds
    @Singleton
    abstract fun bindEventAckPort(impl: CompositeEventAckAdapter): EventAckPort
}