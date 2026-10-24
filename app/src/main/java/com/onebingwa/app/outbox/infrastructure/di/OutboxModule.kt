package com.onebingwa.app.outbox.infrastructure.di

import com.onebingwa.app.outbox.application.ports.outbound.OutboxPort
import com.onebingwa.app.outbox.infrastructure.adapters.RoomOutboxAdapter
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class OutboxModule {
    @Singleton
    @Binds
    abstract fun bindOutboxPort(impl: RoomOutboxAdapter): OutboxPort
}
