package com.onebingwa.app.testutil.di

import com.onebingwa.app.kubelet.application.ports.outbound.KubeletReportPort
import com.onebingwa.app.kubelet.application.ports.outbound.NodeCapabilityPort
import com.onebingwa.app.kubelet.domain.DeviceReport
import com.onebingwa.app.kubelet.domain.Kubelet
import com.onebingwa.app.kubelet.domain.NodeReport
import com.onebingwa.app.kubelet.infrastructure.di.KubeletModule
import com.onebingwa.app.testutil.TestFakes
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import javax.inject.Singleton

@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [KubeletModule::class],
)
object TestKubeletModule {
    @Provides
    @Singleton
    fun provideKubelet(): Kubelet = TestFakes.kubelet

    @Provides
    @Singleton
    fun provideNodeCapabilityPort(): NodeCapabilityPort = object : NodeCapabilityPort {
        override fun canRunUssd(): Boolean = true
        override fun canSendMessages(): Boolean = true
    }

    @Provides
    @Singleton
    fun provideKubeletReportPort(): KubeletReportPort = object : KubeletReportPort {
        override suspend fun reportDevice(report: DeviceReport) = Unit
        override suspend fun reportNodes(reports: List<NodeReport>) = Unit
        override suspend fun renewPresenceLease() = Unit
    }
}
