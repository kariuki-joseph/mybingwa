package com.onebingwa.app.kubelet.infrastructure.di

import com.onebingwa.app.kubelet.application.ports.outbound.NodeCapabilityPort
import com.onebingwa.app.kubelet.domain.Kubelet
import com.onebingwa.app.kubelet.infrastructure.AndroidKubelet
import com.onebingwa.app.kubelet.infrastructure.adapter.AndroidNodeCapabilityProbe
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class KubeletModule {

    @Binds
    @Singleton
    abstract fun bindKubelet(impl: AndroidKubelet): Kubelet

    @Binds
    @Singleton
    abstract fun bindNodeCapabilityPort(impl: AndroidNodeCapabilityProbe): NodeCapabilityPort
}
