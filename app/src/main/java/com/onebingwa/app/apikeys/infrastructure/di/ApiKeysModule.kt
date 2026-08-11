package com.onebingwa.app.apikeys.infrastructure.di

import com.onebingwa.app.apikeys.domain.port.inbound.ApiKeysPort
import com.onebingwa.app.apikeys.domain.port.outbound.ApiKeysRemotePort
import com.onebingwa.app.apikeys.infrastructure.adapter.ApiKeysAdapter
import com.onebingwa.app.apikeys.infrastructure.adapter.ApiKeysRemoteAdapter
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ApiKeysModule {

    @Binds
    @Singleton
    abstract fun bindApiKeysPort(impl: ApiKeysAdapter): ApiKeysPort

    @Binds
    @Singleton
    abstract fun bindApiKeysRemotePort(impl: ApiKeysRemoteAdapter): ApiKeysRemotePort
}
