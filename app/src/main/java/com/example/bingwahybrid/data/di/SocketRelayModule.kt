package com.example.bingwahybrid.data.di

import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.repository.TransactionRepository
import com.example.bingwahybrid.domain.usecase.portal.OfferRelay
import com.example.bingwahybrid.domain.usecase.portal.SocketRelay
import com.example.bingwahybrid.domain.usecase.portal.TransactionRelay
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SocketRelayModule {

    @Provides
    @Singleton
    fun provideTransactionRelay(
        settingsRepository: SettingsRepository,
        transactionRepository: TransactionRepository,
    ): TransactionRelay {
        return TransactionRelay(settingsRepository, transactionRepository )
    }

    @Provides
    @IntoSet
    fun bindTransactionRelayAsSocketRelay(
        transactionRelay: TransactionRelay,
    ): SocketRelay = transactionRelay

    @Provides
    @Singleton
    fun provideOfferRelay(): OfferRelay {
        return OfferRelay()
    }

    @Provides
    @IntoSet
    fun bindOfferRelayAsSocketRelay(
        offerRelay: OfferRelay,
    ): SocketRelay = offerRelay
}