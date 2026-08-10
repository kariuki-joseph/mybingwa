package com.onebingwa.app.successpatterns.infrastructure.di

import com.onebingwa.app.successpatterns.domain.port.inbound.SuccessPatternsPort
import com.onebingwa.app.successpatterns.domain.port.outbound.SuccessPatternRemotePort
import com.onebingwa.app.successpatterns.domain.port.outbound.SuccessPatternStorePort
import com.onebingwa.app.successpatterns.infrastructure.adapter.ApiSuccessPatternRemoteAdapter
import com.onebingwa.app.successpatterns.infrastructure.adapter.SecureSuccessPatternStoreAdapter
import com.onebingwa.app.successpatterns.infrastructure.adapter.SuccessPatternsAdapter
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SuccessPatternsModule {

    @Binds
    @Singleton
    abstract fun bindSuccessPatternsPort(impl: SuccessPatternsAdapter): SuccessPatternsPort

    @Binds
    @Singleton
    abstract fun bindSuccessPatternRemotePort(
        impl: ApiSuccessPatternRemoteAdapter,
    ): SuccessPatternRemotePort

    @Binds
    @Singleton
    abstract fun bindSuccessPatternStorePort(
        impl: SecureSuccessPatternStoreAdapter,
    ): SuccessPatternStorePort
}
