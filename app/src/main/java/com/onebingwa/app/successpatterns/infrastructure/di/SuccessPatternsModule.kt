package com.onebingwa.app.successpatterns.infrastructure.di

import com.onebingwa.app.commandcentre.domain.handler.PrioritizedEventHandler
import com.onebingwa.app.successpatterns.application.ports.inbound.ClassifyUssdSuccess
import com.onebingwa.app.successpatterns.application.ports.inbound.ReconcileSuccessPatterns
import com.onebingwa.app.successpatterns.application.ports.inbound.RefreshSuccessPatternConfig
import com.onebingwa.app.successpatterns.application.ports.outbound.JoinedClusterOfferScope
import com.onebingwa.app.successpatterns.application.ports.outbound.SuccessPatternConfigRepository
import com.onebingwa.app.successpatterns.application.ports.outbound.SuccessPatternConfigSource
import com.onebingwa.app.successpatterns.application.service.ClassifyUssdSuccessHandler
import com.onebingwa.app.successpatterns.application.service.ReconcileSuccessPatternsHandler
import com.onebingwa.app.successpatterns.application.service.RefreshSuccessPatternConfigHandler
import com.onebingwa.app.successpatterns.infrastructure.adapters.inbound.websocket.CentrifugoSuccessPatternsSyncHandler
import com.onebingwa.app.successpatterns.infrastructure.adapters.outbound.api.ApiSuccessPatternConfigSource
import com.onebingwa.app.successpatterns.infrastructure.adapters.outbound.persistence.SecureSuccessPatternStoreAdapter
import com.onebingwa.app.successpatterns.infrastructure.adapters.outbound.scope.JoinedClusterOfferScopeAdapter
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
    abstract fun bindReconcileSuccessPatterns(
        impl: ReconcileSuccessPatternsHandler,
    ): ReconcileSuccessPatterns

    @Binds
    @Singleton
    abstract fun bindRefreshSuccessPatternConfig(
        impl: RefreshSuccessPatternConfigHandler,
    ): RefreshSuccessPatternConfig

    @Binds
    @Singleton
    abstract fun bindJoinedClusterOfferScope(
        impl: JoinedClusterOfferScopeAdapter,
    ): JoinedClusterOfferScope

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
    ): PrioritizedEventHandler
}
