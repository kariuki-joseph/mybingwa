package com.onebingwa.app.applifecycle.domain

import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface BootUnlockEntryPoint {
    fun appLifecycleManager(): AppLifecycleManager
}
