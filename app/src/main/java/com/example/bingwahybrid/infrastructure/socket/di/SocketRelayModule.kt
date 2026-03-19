package com.example.bingwahybrid.infrastructure.socket.di

import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import com.example.bingwahybrid.domain.portal.AirtimeRelay
import com.example.bingwahybrid.domain.portal.AppRelay
import com.example.bingwahybrid.domain.portal.KpiRelay
import com.example.bingwahybrid.domain.portal.OfferRelay
import com.example.bingwahybrid.domain.portal.SocketRelay
import com.example.bingwahybrid.domain.portal.TransactionRelay
import com.example.bingwahybrid.domain.repository.AgentCommissionRepository
import com.example.bingwahybrid.domain.repository.BalanceRepository
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.repository.StatisticsRepository
import com.example.bingwahybrid.domain.repository.TransactionRepository
import com.example.bingwahybrid.domain.security.TokenRefreshService
import com.example.bingwahybrid.domain.security.repository.TokenRepository
import com.example.bingwahybrid.domain.app_lifecycle.interfaces.AppControl
import com.example.bingwahybrid.domain.subscriptions.repository.SubscriptionRepository
import com.example.bingwahybrid.domain.usecase.DeleteTransactionUseCase
import com.example.bingwahybrid.domain.usecase.RetryTransactionUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import javax.inject.Provider
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SocketRelayModule {

    @Provides
    @Singleton
    fun provideTransactionRelay(
        settingsRepository: SettingsRepository,
        transactionRepository: TransactionRepository,
        retryTransactionUseCaseProvider: Provider<RetryTransactionUseCase>,
        deleteTransactionUseCaseProvider: Provider<DeleteTransactionUseCase>,
    ): TransactionRelay {
        return TransactionRelay(
            settingsRepository,
            transactionRepository,
            retryTransactionUseCaseProvider,
            deleteTransactionUseCaseProvider
        )
    }

    @Provides
    @IntoSet
    fun bindTransactionRelayAsSocketRelay(
        transactionRelay: TransactionRelay,
    ): SocketRelay = transactionRelay

    @Provides
    @Singleton
    fun provideOfferRelay(
        offerRepository: OfferRepository,
        settingsRepository: SettingsRepository,
    ): OfferRelay {
        return OfferRelay(
            offerRepository,
            settingsRepository
        )
    }

    @Provides
    @IntoSet
    fun bindOfferRelayAsSocketRelay(
        offerRelay: OfferRelay,
    ): SocketRelay = offerRelay

    @Provides
    @Singleton
    fun provideAirtimeRelay(
        balanceRepository: BalanceRepository,
        statisticsRepository: StatisticsRepository,
        settingsRepository: SettingsRepository,
    ): AirtimeRelay {
        return AirtimeRelay(
            balanceRepository, statisticsRepository,
            settingsRepository,
        )
    }

    @Provides
    @IntoSet
    fun bindAirtimeRelayAsSocketRelay(
        airtimeRelay: AirtimeRelay,
    ): SocketRelay = airtimeRelay

    @Provides
    @Singleton
    fun provideKpiRelay(
        transactionRepository: TransactionRepository,
        subscriptionRepository: SubscriptionRepository,
        agentCommissionRepository: AgentCommissionRepository,
        settingsRepository: SettingsRepository,
    ): KpiRelay {
        return KpiRelay(
            transactionRepository,
            subscriptionRepository,
            agentCommissionRepository,
            settingsRepository
        )
    }

    @Provides
    @IntoSet
    fun bindKpiRelayAsSocketRelay(
        kpiRelay: KpiRelay,
    ): SocketRelay = kpiRelay

    @Provides
    @Singleton
    fun provideAppRelay(
        appControl: AppControl,
        settingsRepository: SettingsRepository,
        tokenRepository: TokenRepository,
        tokenRefreshService: TokenRefreshService,
    ): AppRelay {
        return AppRelay(appControl, settingsRepository, tokenRepository, tokenRefreshService)
    }

    @Provides
    @IntoSet
    fun bindAppRelayAsSocketRelay(
        appRelay: AppRelay,
    ): SocketRelay = appRelay
}