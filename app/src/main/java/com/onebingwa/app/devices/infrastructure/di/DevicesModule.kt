package com.onebingwa.app.devices.infrastructure.di

import com.onebingwa.app.devices.domain.port.inbound.DevicesPort
import com.onebingwa.app.devices.domain.port.outbound.DeviceLocalStorePort
import com.onebingwa.app.devices.domain.port.outbound.DeviceRemotePort
import com.onebingwa.app.devices.infrastructure.adapter.ApiDeviceRemoteAdapter
import com.onebingwa.app.devices.infrastructure.adapter.DevicesAdapter
import com.onebingwa.app.devices.infrastructure.adapter.SecureDeviceStoreAdapter
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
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
}
