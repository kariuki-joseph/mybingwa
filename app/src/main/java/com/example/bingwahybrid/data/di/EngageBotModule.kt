package com.example.bingwahybrid.data.di

import com.example.bingwahybrid.data.engagebot.dao.EngageBotDao
import com.example.bingwahybrid.data.engagebot.dao.EngageBotSessionDao
import com.example.bingwahybrid.data.engagebot.repository.EngageBotRepositoryImpl
import com.example.bingwahybrid.domain.engagebot.lifecycle.EngageBotSessionLifecycle
import com.example.bingwahybrid.domain.engagebot.repository.EngageBotRepository
import com.example.bingwahybrid.infrastructure.engagebot.lifecycle.BingwaEngageBotSessionLifecycle
import com.example.bingwahybrid.data.local.database.AppDatabase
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
