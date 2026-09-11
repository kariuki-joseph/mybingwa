package com.onebingwa.app.data.di

import com.onebingwa.app.data.local.preferences.EncryptedPreferencesManager
import com.onebingwa.app.data.remote.api.ApiService
import com.onebingwa.app.centrifugo.domain.port.inbound.CentrifugoPort
import com.onebingwa.app.transactions.engine.DialUssdUseCase
import com.onebingwa.app.transactions.engine.FormatUssdUseCase
import com.onebingwa.app.updates.domain.repository.AppUpdateRepository
import com.onebingwa.app.settings.domain.repository.SettingsRepository
import com.onebingwa.app.transactions.domain.repository.TransactionRepository
import com.onebingwa.app.transactions.ussd.domain.repository.UssdSessionManager
import com.onebingwa.app.offers.domain.port.outbound.OfferStorePort
import com.onebingwa.app.transactions.ussd.domain.repository.UssdStepsRepository
import com.onebingwa.app.security.domain.DeviceIdProvider
import com.onebingwa.app.applifecycle.domain.interfaces.AppControl
import com.onebingwa.app.subscriptions.domain.repository.SubscriptionRepository
import com.onebingwa.app.engagebot.domain.lifecycle.EngageBotSessionLifecycle
import com.onebingwa.app.transactions.domain.usecases.GetTransactionUseCase
import com.onebingwa.app.transactions.domain.usecases.RescheduleTransactionUseCase
import com.onebingwa.app.messaging.domain.usecase.SendSmsUseCase
import com.onebingwa.app.contacts.domain.usecase.SyncPhonebookContactsUseCase
import com.onebingwa.app.subscriptions.domain.usecase.SubscriptionIdFetcherUseCase
import com.onebingwa.app.worker.domain.WorkerCredentialPort
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface WorkerEntryPoint {
    fun transactionRepository(): TransactionRepository
    fun settingsRepository(): SettingsRepository
    fun getTransactionUseCase(): GetTransactionUseCase

    fun subscriptionRepository(): SubscriptionRepository
    fun subscriptionIdFetcherUseCase(): SubscriptionIdFetcherUseCase
    fun formatUssdUseCase(): FormatUssdUseCase
    fun dialUssdUseCase(): DialUssdUseCase
    fun appUpdateRepository(): AppUpdateRepository
    fun ussdSessionManager(): UssdSessionManager
    fun ussdStepsRepository(): UssdStepsRepository
    fun apiService(): ApiService
    fun rescheduleTransactionUseCase(): RescheduleTransactionUseCase
    fun getAppControl(): AppControl
    fun offerRepository(): OfferStorePort
    fun deviceIdProvider(): DeviceIdProvider
    fun encryptedPreferencesManager(): EncryptedPreferencesManager
    fun sendSmsUseCase(): SendSmsUseCase
    fun engageBotSessionLifecycle(): EngageBotSessionLifecycle
    fun syncPhonebookContactsUseCase(): SyncPhonebookContactsUseCase
    fun centrifugoPort(): CentrifugoPort
    fun workerCredentials(): WorkerCredentialPort
}
