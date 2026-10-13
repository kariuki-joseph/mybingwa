package com.onebingwa.app.worker.infrastructure.di

import com.onebingwa.app.commandcentre.domain.handler.PrioritizedEventHandler
import com.onebingwa.app.worker.application.ports.outbound.GroupJoinPort
import com.onebingwa.app.worker.application.ports.outbound.WorkerCredentialPort
import com.onebingwa.app.worker.infrastructure.adapters.GroupJoinAdapter
import com.onebingwa.app.worker.infrastructure.adapters.inbound.websocket.ClusterCapabilitiesChangedHandler
import com.onebingwa.app.worker.infrastructure.adapters.SecureWorkerStoreAdapter
import dagger.Binds
import dagger.Module
import dagger.multibindings.IntoSet
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class WorkerModule {

    @Binds
    @Singleton
    abstract fun bindWorkerCredentialPort(impl: SecureWorkerStoreAdapter): WorkerCredentialPort

    @Binds
    @Singleton
    abstract fun bindGroupJoinPort(impl: GroupJoinAdapter): GroupJoinPort

    @Binds
    @IntoSet
    abstract fun bindClusterCapabilitiesChangedHandler(
        handler: ClusterCapabilitiesChangedHandler,
    ): PrioritizedEventHandler
}
