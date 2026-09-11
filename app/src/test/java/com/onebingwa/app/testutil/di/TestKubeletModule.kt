package com.onebingwa.app.testutil.di

import com.onebingwa.app.kubelet.domain.Kubelet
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
}
