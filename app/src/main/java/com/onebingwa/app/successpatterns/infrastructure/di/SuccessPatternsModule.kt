package com.onebingwa.app.successpatterns.infrastructure.di

import com.onebingwa.app.commands.domain.handler.PrioritizedCommandHandler
import com.onebingwa.app.successpatterns.application.ports.inbound.ClassifyUssdSuccess
import com.onebingwa.app.successpatterns.application.ports.inbound.RefreshSuccessPatternConfig
import com.onebingwa.app.successpatterns.application.ports.outbound.SuccessPatternConfigRepository
import com.onebingwa.app.successpatterns.application.ports.outbound.SuccessPatternConfigSource
import com.onebingwa.app.successpatterns.application.service.ClassifyUssdSuccessHandler
import com.onebingwa.app.successpatterns.application.service.RefreshSuccessPatternConfigHandler
import com.onebingwa.app.successpatterns.infrastructure.adapters.inbound.websocket.CentrifugoSuccessPatternsSyncHandler
import com.onebingwa.app.successpatterns.infrastructure.adapters.outbound.api.ApiSuccessPatternConfigSource
import com.onebingwa.app.successpatterns.infrastructure.adapters.outbound.persistence.SecureSuccessPatternStoreAdapter
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SuccessPatternsModule {

    @Binds
    @Singleton
    abstract fun bindRefreshSuccessPatternConfig(
        impl: RefreshSuccessPatternConfigHandler,
    ): RefreshSuccessPatternConfig

    @Binds
    @Singleton
    abstract fun bindClassifyUssdSuccess(
        impl: ClassifyUssdSuccessHandler,
    ): ClassifyUssdSuccess

    @Binds
    @Singleton
    abstract fun bindSuccessPatternConfigSource(
        impl: ApiSuccessPatternConfigSource,
    ): SuccessPatternConfigSource

    @Binds
    @Singleton
    abstract fun bindSuccessPatternConfigRepository(
        impl: SecureSuccessPatternStoreAdapter,
    ): SuccessPatternConfigRepository

    @Binds
    @IntoSet
    abstract fun bindCentrifugoSuccessPatternsSyncHandler(
        handler: CentrifugoSuccessPatternsSyncHandler,
    ): PrioritizedCommandHandler
}
