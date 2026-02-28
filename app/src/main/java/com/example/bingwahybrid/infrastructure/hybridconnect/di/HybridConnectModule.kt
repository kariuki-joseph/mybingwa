package com.example.bingwahybrid.infrastructure.hybridconnect.di

import com.example.bingwahybrid.domain.hybridconnect.HybridConnectWebSocketClient
import com.example.bingwahybrid.domain.hybridconnect.OnHybridConnectMessageListener
import com.example.bingwahybrid.infrastructure.hybridconnect.HybridConnectWebSocketClientImpl
import com.example.bingwahybrid.infrastructure.hybridconnect.relay.HybridConnectAirtimeRelay
import com.example.bingwahybrid.infrastructure.hybridconnect.relay.HybridConnectAppRelay
import com.example.bingwahybrid.infrastructure.hybridconnect.relay.HybridConnectMessageRelay
import com.example.bingwahybrid.infrastructure.hybridconnect.relay.HybridConnectPingPongRelay
import com.example.bingwahybrid.infrastructure.hybridconnect.relay.contract.HybridConnectRelay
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
