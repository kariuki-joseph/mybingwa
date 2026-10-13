package com.onebingwa.app.engagebot.infrastructure.di

import com.onebingwa.app.engagebot.infrastructure.dao.EngageBotDao
import com.onebingwa.app.engagebot.infrastructure.dao.EngageBotSessionDao
import com.onebingwa.app.engagebot.infrastructure.repository.EngageBotRepositoryImpl
import com.onebingwa.app.engagebot.domain.lifecycle.EngageBotSessionLifecycle
import com.onebingwa.app.engagebot.application.ports.inbound.EngageBotSessionPort
import com.onebingwa.app.engagebot.domain.repository.EngageBotRepository
import com.onebingwa.app.engagebot.infrastructure.lifecycle.BingwaEngageBotSessionLifecycle
import com.onebingwa.app.data.local.database.AppDatabase
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class EngageBotModule {
    companion object {
        @Provides
        @Singleton
        fun provideEngageBotDao(db: AppDatabase): EngageBotDao = db.engageBotDao()

        @Provides
        @Singleton
        fun provideEngageBotSessionDao(db: AppDatabase): EngageBotSessionDao =
            db.engageBotSessionDao()
    }

    @Binds
    @Singleton
    abstract fun bindEngageBotRepository(impl: EngageBotRepositoryImpl): EngageBotRepository

    @Binds
    @Singleton
    abstract fun bindEngageBotSessionLifecycle(
        impl: BingwaEngageBotSessionLifecycle,
    ): EngageBotSessionLifecycle

    @Binds
    @Singleton
    abstract fun bindEngageBotSessionPort(
        impl: EngageBotSessionLifecycle,
    ): EngageBotSessionPort
}
