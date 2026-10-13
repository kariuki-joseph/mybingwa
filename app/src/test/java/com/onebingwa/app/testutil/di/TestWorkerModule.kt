package com.onebingwa.app.testutil.di

import com.onebingwa.app.testutil.TestFakes
import com.onebingwa.app.worker.application.ports.outbound.GroupJoinPort
import com.onebingwa.app.worker.application.ports.outbound.WorkerCredentialPort
import com.onebingwa.app.worker.infrastructure.di.WorkerModule
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import io.mockk.mockk
import javax.inject.Singleton

@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [WorkerModule::class],
)
object TestWorkerModule {
    @Provides
    @Singleton
    fun provideWorkerCredentialPort(): WorkerCredentialPort = TestFakes.workerCredentials

    @Provides
    @Singleton
    fun provideGroupJoinPort(): GroupJoinPort = TestFakes.groupJoinPort
}
