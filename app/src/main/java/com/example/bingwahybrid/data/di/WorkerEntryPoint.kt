package com.example.bingwahybrid.data.di

import com.example.bingwahybrid.data.local.dao.SubscriptionPlanDao
import com.example.bingwahybrid.data.local.preferences.EncryptedPreferencesManager
import com.example.bingwahybrid.data.remote.api.ApiService
import com.example.bingwahybrid.domain.transactions.engine.DialUssdUseCase
import com.example.bingwahybrid.domain.engine.FormatUssdUseCase
import com.example.bingwahybrid.domain.account.repository.AccountHealthRepository
import com.example.bingwahybrid.domain.updates.repository.AppUpdateRepository
import com.example.bingwahybrid.domain.auth.repository.AuthRepository
import com.example.bingwahybrid.domain.customers.repository.CustomerRepository
import com.example.bingwahybrid.domain.settings.repository.SettingsRepository
import com.example.bingwahybrid.domain.subscriptions.repository.SubscriptionPackageRepository
import com.example.bingwahybrid.domain.transactions.repository.TransactionRepository
import com.example.bingwahybrid.domain.ussd.repository.UssdSessionManager
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import com.example.bingwahybrid.domain.ussd.repository.UssdStepsRepository
import com.example.bingwahybrid.domain.security.DeviceIdProvider
import com.example.bingwahybrid.domain.security.TokenRefreshService
import com.example.bingwahybrid.domain.security.repository.TokenRepository
import com.example.bingwahybrid.domain.app_lifecycle.interfaces.AppControl
import com.example.bingwahybrid.domain.statistics.usecase.IncrementAgentCommissionUseCase
import com.example.bingwahybrid.domain.subscriptions.repository.SubscriptionRepository
import com.example.bingwahybrid.domain.engagebot.lifecycle.EngageBotSessionLifecycle
import com.example.bingwahybrid.domain.transactions.usecases.GetTransactionUseCase
import com.example.bingwahybrid.domain.auth.usecase.LogoutUserUseCase
import com.example.bingwahybrid.domain.transactions.usecases.RescheduleTransactionUseCase
import com.example.bingwahybrid.domain.messaging.usecase.SendAutoReplyMessageUseCase
import com.example.bingwahybrid.domain.messaging.usecase.SendSmsUseCase
import com.example.bingwahybrid.domain.contacts.usecase.SyncPhonebookContactsUseCase
import com.example.bingwahybrid.domain.usecase.SubscriptionIdFetcherUseCase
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
    fun offerRepository(): OfferRepository
    fun tokenRepository(): TokenRepository
    fun deviceIdProvider(): DeviceIdProvider
    fun tokenRefreshService(): TokenRefreshService
    fun subscriptionPlanDao(): SubscriptionPlanDao
    fun encryptedPreferencesManager(): EncryptedPreferencesManager
    fun sendSmsUseCase(): SendSmsUseCase
    fun engageBotSessionLifecycle(): EngageBotSessionLifecycle
    fun syncPhonebookContactsUseCase(): SyncPhonebookContactsUseCase
}