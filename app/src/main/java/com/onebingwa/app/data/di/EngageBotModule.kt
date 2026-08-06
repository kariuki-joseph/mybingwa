package com.onebingwa.app.data.di

import com.onebingwa.app.data.engagebot.dao.EngageBotDao
import com.onebingwa.app.data.engagebot.dao.EngageBotSessionDao
import com.onebingwa.app.data.engagebot.repository.EngageBotRepositoryImpl
import com.onebingwa.app.domain.engagebot.lifecycle.EngageBotSessionLifecycle
import com.onebingwa.app.domain.engagebot.repository.EngageBotRepository
import com.onebingwa.app.infrastructure.engagebot.lifecycle.BingwaEngageBotSessionLifecycle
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
}
