package com.onebingwa.app.data.di

import com.onebingwa.app.data.local.dao.SubscriptionPlanDao
import com.onebingwa.app.data.local.preferences.EncryptedPreferencesManager
import com.onebingwa.app.data.remote.api.ApiService
import com.onebingwa.app.centrifugo.domain.port.inbound.CentrifugoPort
import com.onebingwa.app.domain.transactions.engine.DialUssdUseCase
import com.onebingwa.app.domain.engine.FormatUssdUseCase
import com.onebingwa.app.domain.account.repository.AccountHealthRepository
import com.onebingwa.app.domain.updates.repository.AppUpdateRepository
import com.onebingwa.app.domain.auth.repository.AuthRepository
import com.onebingwa.app.domain.customers.repository.CustomerRepository
import com.onebingwa.app.domain.settings.repository.SettingsRepository
import com.onebingwa.app.domain.subscriptions.repository.SubscriptionPackageRepository
import com.onebingwa.app.domain.transactions.repository.TransactionRepository
import com.onebingwa.app.domain.ussd.repository.UssdSessionManager
import com.onebingwa.app.offers.domain.port.outbound.OfferStorePort
import com.onebingwa.app.domain.ussd.repository.UssdStepsRepository
import com.onebingwa.app.domain.security.DeviceIdProvider
import com.onebingwa.app.domain.security.TokenRefreshService
import com.onebingwa.app.domain.security.repository.TokenRepository
import com.onebingwa.app.domain.app_lifecycle.interfaces.AppControl
import com.onebingwa.app.domain.statistics.usecase.IncrementAgentCommissionUseCase
import com.onebingwa.app.domain.subscriptions.repository.SubscriptionRepository
import com.onebingwa.app.domain.engagebot.lifecycle.EngageBotSessionLifecycle
import com.onebingwa.app.domain.transactions.usecases.GetTransactionUseCase
import com.onebingwa.app.domain.auth.usecase.LogoutUserUseCase
import com.onebingwa.app.domain.transactions.usecases.RescheduleTransactionUseCase
import com.onebingwa.app.domain.messaging.usecase.SendAutoReplyMessageUseCase
import com.onebingwa.app.domain.messaging.usecase.SendSmsUseCase
import com.onebingwa.app.domain.contacts.usecase.SyncPhonebookContactsUseCase
import com.onebingwa.app.domain.usecase.SubscriptionIdFetcherUseCase
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface WorkerEntryPoint {
    fun transactionRepository(): TransactionRepository
    fun settingsRepository(): SettingsRepository
    fun getTransactionUseCase(): GetTransactionUseCase
    fun incrementAgentCommissionUseCase(): IncrementAgentCommissionUseCase
    fun sendAutoReplyMessageUseCase(): SendAutoReplyMessageUseCase

    fun subscriptionRepository(): SubscriptionRepository
    fun subscriptionPackageRepository(): SubscriptionPackageRepository
    fun subscriptionIdFetcherUseCase(): SubscriptionIdFetcherUseCase
    fun formatUssdUseCase(): FormatUssdUseCase
    fun dialUssdUseCase(): DialUssdUseCase
    fun appUpdateRepository(): AppUpdateRepository
    fun ussdSessionManager(): UssdSessionManager
    fun ussdStepsRepository(): UssdStepsRepository
    fun apiService(): ApiService
    fun authRepository(): AuthRepository
    fun logoutUserUseCase(): LogoutUserUseCase
    fun accountHealthRepository(): AccountHealthRepository
    fun rescheduleTransactionUseCase(): RescheduleTransactionUseCase
    fun customerRepository(): CustomerRepository
    fun getAppControl(): AppControl
    fun offerRepository(): OfferStorePort
    fun tokenRepository(): TokenRepository
    fun deviceIdProvider(): DeviceIdProvider
    fun tokenRefreshService(): TokenRefreshService
    fun subscriptionPlanDao(): SubscriptionPlanDao
    fun encryptedPreferencesManager(): EncryptedPreferencesManager
    fun sendSmsUseCase(): SendSmsUseCase
    fun engageBotSessionLifecycle(): EngageBotSessionLifecycle
    fun syncPhonebookContactsUseCase(): SyncPhonebookContactsUseCase
    fun centrifugoPort(): CentrifugoPort
}