package com.example.bingwahybrid.data.di

import com.example.bingwahybrid.data.engagebot.dao.EngageBotDao
import com.example.bingwahybrid.data.engagebot.dao.EngageBotSessionDao
import com.example.bingwahybrid.data.engagebot.repository.EngageBotRepositoryImpl
import com.example.bingwahybrid.data.engagebot.repository.EngageBotSessionRepositoryImpl
import com.example.bingwahybrid.data.local.database.AppDatabase
import com.example.bingwahybrid.domain.engagebot.EngageBotService
import com.example.bingwahybrid.domain.engagebot.eventhandler.OnAlternativeEngageNumber
import com.example.bingwahybrid.domain.engagebot.eventhandler.OnEngageBotSessionEnd
import com.example.bingwahybrid.domain.engagebot.eventhandler.OnInvalidInput
import com.example.bingwahybrid.domain.engagebot.eventhandler.OnEngageBotTimeout
import com.example.bingwahybrid.domain.engagebot.eventhandler.OnMultipleSessions
import com.example.bingwahybrid.domain.engagebot.eventhandler.OnStartEngageBot
import com.example.bingwahybrid.domain.engagebot.repository.EngageBotRepository
import com.example.bingwahybrid.domain.engagebot.repository.EngageBotSessionRepository
import com.example.bingwahybrid.infrastructure.engagebot.EngageBotServiceImpl
import com.example.bingwahybrid.infrastructure.engagebot.handlers.EngageBotSessionEndHandler
import com.example.bingwahybrid.infrastructure.engagebot.handlers.EngageBotTimeoutHandler
import com.example.bingwahybrid.infrastructure.engagebot.handlers.OnMultipleSessionsHandler
import com.example.bingwahybrid.infrastructure.engagebot.handlers.OnStartEngageBotHandler
import com.example.bingwahybrid.infrastructure.engagebot.handlers.ProcessOnAlternativeEngageNumber
import com.example.bingwahybrid.infrastructure.engagebot.handlers.OnInvalidInputHandler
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
    abstract fun bindAlternativeEngageNumberHandler(impl: ProcessOnAlternativeEngageNumber): OnAlternativeEngageNumber

    @Binds
    @Singleton
    abstract fun bindEngageBotInvalidInputHandler(impl: OnInvalidInputHandler): OnInvalidInput

    @Binds
    @Singleton
    abstract fun bindOnStartEngageBotHandler(impl: OnStartEngageBotHandler): OnStartEngageBot

    @Binds
    @Singleton
    abstract fun bindEngageBotSessionRepository(impl: EngageBotSessionRepositoryImpl): EngageBotSessionRepository

    @Binds
    @Singleton
    abstract fun bindEngageBotTimeoutHandler(impl: EngageBotTimeoutHandler): OnEngageBotTimeout

    @Binds
    @Singleton
    abstract fun bindOnMultipleSessionsHandler(impl: OnMultipleSessionsHandler): OnMultipleSessions

    @Binds
    @Singleton
    abstract fun bindEngageBotSessionEndHandler(impl: EngageBotSessionEndHandler): OnEngageBotSessionEnd

    @Binds
    @Singleton
    abstract fun bindEngageBotService(impl: EngageBotServiceImpl): EngageBotService
}