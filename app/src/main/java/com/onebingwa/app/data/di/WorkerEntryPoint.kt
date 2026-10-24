package com.onebingwa.app.data.di

import com.onebingwa.app.data.remote.api.ApiService
import com.onebingwa.app.engagebot.domain.lifecycle.EngageBotSessionLifecycle
import com.onebingwa.app.offers.application.ports.outbound.OfferStorePort
import com.onebingwa.app.settings.domain.repository.SettingsRepository
import com.onebingwa.app.successpatterns.application.ports.inbound.RefreshSuccessPatternConfig
import com.onebingwa.app.transactions.domain.repository.TransactionRepository
import com.onebingwa.app.transactions.engine.DialUssdUseCase
import com.onebingwa.app.updates.domain.repository.AppUpdateRepository
import com.onebingwa.app.worker.application.ports.outbound.WorkerCredentialPort
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface WorkerEntryPoint {
    fun transactionRepository(): TransactionRepository
    fun settingsRepository(): SettingsRepository
    fun dialUssdUseCase(): DialUssdUseCase
    fun appUpdateRepository(): AppUpdateRepository
    fun apiService(): ApiService
    fun offerRepository(): OfferStorePort
    fun engageBotSessionLifecycle(): EngageBotSessionLifecycle
    fun workerCredentials(): WorkerCredentialPort
    fun refreshSuccessPatternConfig(): RefreshSuccessPatternConfig
}
