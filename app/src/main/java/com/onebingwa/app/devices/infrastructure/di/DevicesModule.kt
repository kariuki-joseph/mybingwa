package com.onebingwa.app.devices.infrastructure.di

import com.onebingwa.app.devices.application.ports.inbound.DeviceRegistryPort
import com.onebingwa.app.devices.application.ports.inbound.DevicesPort
import com.onebingwa.app.devices.application.ports.outbound.DeviceLocalStorePort
import com.onebingwa.app.devices.application.ports.outbound.DeviceRemotePort
import com.onebingwa.app.commandcentre.domain.handler.PrioritizedCommandHandler
import com.onebingwa.app.devices.domain.registry.repository.DeviceRepository
import com.onebingwa.app.devices.infrastructure.adapter.ApiDeviceRemoteAdapter
import com.onebingwa.app.devices.infrastructure.adapter.DevicesAdapter
import com.onebingwa.app.devices.infrastructure.adapter.SecureDeviceStoreAdapter
import com.onebingwa.app.devices.infrastructure.adapters.inbound.websocket.UpdateNameCommandHandler
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DevicesModule {

    @Binds
    @Singleton
    abstract fun bindDevicesPort(impl: DevicesAdapter): DevicesPort

    @Binds
    @Singleton
    abstract fun bindDeviceRemotePort(impl: ApiDeviceRemoteAdapter): DeviceRemotePort

    @Binds
    @Singleton
    abstract fun bindDeviceLocalStorePort(impl: SecureDeviceStoreAdapter): DeviceLocalStorePort

    @Binds
    @IntoSet
    abstract fun bindUpdateNameCommandHandler(
        handler: UpdateNameCommandHandler,
    ): PrioritizedCommandHandler
}

@Module
@InstallIn(SingletonComponent::class)
object DeviceRegistryPortModule {

    @Provides
    @Singleton
    fun provideDeviceRegistryPort(repo: DeviceRepository): DeviceRegistryPort = repo
}
