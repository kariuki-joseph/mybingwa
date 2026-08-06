package com.onebingwa.app.domain.di

import com.onebingwa.app.data.ussd.repository.UssdSessionManagerImpl
import com.onebingwa.app.domain.ussd.repository.UssdSessionManager
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class UssdModule {
    @Binds
    @Singleton
    abstract fun bindUssdSessionManager(
        impl: UssdSessionManagerImpl,
    ): UssdSessionManager
}