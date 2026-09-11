package com.onebingwa.app.domain.app_lifecycle

import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface BootUnlockEntryPoint {
    fun appLifecycleManager(): AppLifecycleManager
}
