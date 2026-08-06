package com.onebingwa.app.infrastructure.hybridconnect.di

import com.onebingwa.app.domain.hybridconnect.HybridConnectWebSocketClient
import com.onebingwa.app.domain.hybridconnect.OnHybridConnectMessageListener
import com.onebingwa.app.infrastructure.hybridconnect.HybridConnectWebSocketClientImpl
import com.onebingwa.app.infrastructure.hybridconnect.relay.HybridConnectAirtimeRelay
import com.onebingwa.app.infrastructure.hybridconnect.relay.HybridConnectAppRelay
import com.onebingwa.app.infrastructure.hybridconnect.relay.HybridConnectMessageRelay
import com.onebingwa.app.infrastructure.hybridconnect.relay.HybridConnectPingPongRelay
import com.onebingwa.app.infrastructure.hybridconnect.relay.contract.HybridConnectRelay
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class HybridConnectModule {

    @Binds
    @Singleton
    abstract fun bindHybridConnectWebSocketClient(
        impl: HybridConnectWebSocketClientImpl
    ): HybridConnectWebSocketClient

    @Binds
    @IntoSet
    @Singleton
    abstract fun bindHybridConnectAppRelayAsHybridConnectRelay(
        appRelay: HybridConnectAppRelay,
    ): HybridConnectRelay

    @Binds
    @IntoSet
    @Singleton
    abstract fun bindHybridConnectAirtimeRelayAsHybridConnectRelay(
        airtimeRelay: HybridConnectAirtimeRelay,
    ): HybridConnectRelay

    @Binds
    @IntoSet
    @Singleton
    abstract fun bindHybridConnectMessageRelayAsHybridConnectRelay(
        messageRelay: HybridConnectMessageRelay,
    ): HybridConnectRelay

    @Binds
    @IntoSet
    @Singleton
    abstract fun bindHybridConnectPingPongRelayAsHybridConnectRelay(
        pingPongRelay: HybridConnectPingPongRelay,
    ): HybridConnectRelay

    @Binds
    @Singleton
    abstract fun bindOnOnHybridConnectMessageListener(
        relay: HybridConnectMessageRelay
    ): OnHybridConnectMessageListener
}
