package com.onebingwa.app.worker.infrastructure.di

import com.onebingwa.app.ports.outbound.GroupJoinPort
import com.onebingwa.app.ports.outbound.WorkerCredentialPort
import com.onebingwa.app.worker.infrastructure.ApiGroupJoinAdapter
import com.onebingwa.app.worker.infrastructure.SecureWorkerStoreAdapter
import dagger.Binds
import dagger.Module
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
    abstract fun bindGroupJoinPort(impl: ApiGroupJoinAdapter): GroupJoinPort
}
