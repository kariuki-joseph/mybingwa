package com.example.bingwahybrid.infrastructure.hybridconnect.di

import com.example.bingwahybrid.domain.devices.ConnectionManager
import com.example.bingwahybrid.domain.devices.repository.LinkedDevicesRepository
import com.example.bingwahybrid.domain.hybridconnect.HybridConnectWebSocketClient
import com.example.bingwahybrid.infrastructure.hybridconnect.HybridConnectWebSocketClientImpl
import com.example.bingwahybrid.infrastructure.hybridconnect.relay.HybridConnectAirtimeRelay
import com.example.bingwahybrid.infrastructure.hybridconnect.relay.HybridConnectAppRelay
import com.example.bingwahybrid.infrastructure.hybridconnect.relay.HybridConnectMessageRelay
import com.example.bingwahybrid.infrastructure.hybridconnect.relay.contract.HybridConnectRelay
import com.example.bingwahybrid.data.local.preferences.EncryptedPreferencesManager
import com.example.bingwahybrid.domain.hybridconnect.OnHybridConnectMessageListener
import com.google.gson.Gson
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class HybridConnectModule {
    companion object {
        @Provides
        @Singleton
        fun provideGson(): Gson {
            return Gson()
        }

        @Provides
        @Singleton
        fun provideHybridConnectWebSocketClient(
            gson: Gson,
            encryptedPreferencesManager: EncryptedPreferencesManager,
            linkedDevicesRepository: LinkedDevicesRepository,
            connectionManager: ConnectionManager,
            hybridConnectRelays: Set<@JvmSuppressWildcards HybridConnectRelay>
        ): HybridConnectWebSocketClient {
            val client = HybridConnectWebSocketClientImpl(
                gson,
                encryptedPreferencesManager,
                linkedDevicesRepository,
                connectionManager,
                hybridConnectRelays
            )
            hybridConnectRelays.forEach { it.setup(client) }
            return client
        }
    }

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
    @Singleton
    abstract fun bindOnOnHybridConnectMessageListener(
        relay: HybridConnectMessageRelay
    ): OnHybridConnectMessageListener
}
