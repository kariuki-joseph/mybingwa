package com.onebingwa.app.sim.infrastructure.di

import com.onebingwa.app.sim.domain.SimCardService
import com.onebingwa.app.sim.infrastructure.AndroidSimCardService
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SimModule {

    @Binds
    @Singleton
    abstract fun bindSimCardService(impl: AndroidSimCardService): SimCardService
}
