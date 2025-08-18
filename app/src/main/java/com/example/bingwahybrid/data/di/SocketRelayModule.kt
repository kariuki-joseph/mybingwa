package com.example.bingwahybrid.data.di

import com.example.bingwahybrid.domain.repository.OfferRepository
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.repository.TransactionRepository
import com.example.bingwahybrid.domain.repository.BalanceRepository
import com.example.bingwahybrid.domain.repository.SubscriptionPlanRepository
import com.example.bingwahybrid.domain.repository.AgentCommissionRepository
import com.example.bingwahybrid.domain.repository.StatisticsRepository
import com.example.bingwahybrid.domain.usecase.RetryTransactionUseCase
import com.example.bingwahybrid.domain.usecase.portal.OfferRelay
import com.example.bingwahybrid.domain.usecase.portal.SocketRelay
import com.example.bingwahybrid.domain.usecase.portal.TransactionRelay
import com.example.bingwahybrid.domain.usecase.portal.AirtimeRelay
import com.example.bingwahybrid.domain.usecase.portal.KpiRelay
import com.example.bingwahybrid.domain.services.interfaces.AppControl
import com.example.bingwahybrid.domain.usecase.DeleteTransactionUseCase
import com.example.bingwahybrid.domain.usecase.portal.AppRelay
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
        deleteTransactionUseCaseProvider: Provider<DeleteTransactionUseCase>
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
    ): OfferRelay {
        return OfferRelay(offerRepository)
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
        statisticsRepository: StatisticsRepository
    ): AirtimeRelay {
        return AirtimeRelay(balanceRepository, statisticsRepository)
    }

    @Provides
    @IntoSet
    fun bindAirtimeRelayAsSocketRelay(
        airtimeRelay: AirtimeRelay
    ): SocketRelay = airtimeRelay

    @Provides
    @Singleton
    fun provideKpiRelay(
        transactionRepository: TransactionRepository,
        subscriptionPlanRepository: SubscriptionPlanRepository,
        agentCommissionRepository: AgentCommissionRepository
    ): KpiRelay {
        return KpiRelay(
            transactionRepository,
            subscriptionPlanRepository,
            agentCommissionRepository
        )
    }

    @Provides
    @IntoSet
    fun bindKpiRelayAsSocketRelay(
        kpiRelay: KpiRelay
    ): SocketRelay = kpiRelay

    @Provides
    @Singleton
    fun provideAppRelay(
        appControl: AppControl,
        settingsRepository: SettingsRepository
    ): AppRelay {
        return AppRelay(appControl, settingsRepository)
    }

    @Provides
    @IntoSet
    fun bindAppRelayAsSocketRelay(
        appRelay: AppRelay
    ): SocketRelay = appRelay
}