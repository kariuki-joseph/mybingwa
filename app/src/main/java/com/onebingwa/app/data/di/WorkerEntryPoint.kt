package com.onebingwa.app.data.di

import com.onebingwa.app.data.remote.api.ApiService
import com.onebingwa.app.engagebot.domain.lifecycle.EngageBotSessionLifecycle
import com.onebingwa.app.ports.outbound.OfferStorePort
import com.onebingwa.app.ports.outbound.WorkerCredentialPort
import com.onebingwa.app.settings.domain.repository.SettingsRepository
import com.onebingwa.app.subscriptions.domain.usecase.SubscriptionIdFetcherUseCase
import com.onebingwa.app.transactions.domain.repository.TransactionRepository
import com.onebingwa.app.transactions.engine.DialUssdUseCase
import com.onebingwa.app.updates.domain.repository.AppUpdateRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface WorkerEntryPoint {
    fun transactionRepository(): TransactionRepository
    fun settingsRepository(): SettingsRepository
    fun subscriptionIdFetcherUseCase(): SubscriptionIdFetcherUseCase
    fun dialUssdUseCase(): DialUssdUseCase
    fun appUpdateRepository(): AppUpdateRepository
    fun apiService(): ApiService
    fun offerRepository(): OfferStorePort
    fun engageBotSessionLifecycle(): EngageBotSessionLifecycle
    fun workerCredentials(): WorkerCredentialPort
}
