package com.example.bingwahybrid.infrastructure.socket.di

import com.example.bingwahybrid.domain.portal.AirtimeRelay
import com.example.bingwahybrid.domain.portal.AppRelay
import com.example.bingwahybrid.domain.portal.KpiRelay
import com.example.bingwahybrid.domain.portal.OfferRelay
import com.example.bingwahybrid.domain.portal.SocketRelay
import com.example.bingwahybrid.domain.portal.TransactionRelay
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SocketRelayModule {

    @Binds
    @IntoSet
    @Singleton
    abstract fun bindTransactionRelay(transactionRelay: TransactionRelay): SocketRelay

    @Binds
    @IntoSet
    @Singleton
    abstract fun bindOfferRelay(offerRelay: OfferRelay): SocketRelay

    @Binds
    @IntoSet
    @Singleton
    abstract fun bindAirtimeRelay(airtimeRelay: AirtimeRelay): SocketRelay

    @Binds
    @IntoSet
    @Singleton
    abstract fun bindKpiRelay(kpiRelay: KpiRelay): SocketRelay

    @Binds
    @IntoSet
    @Singleton
    abstract fun bindAppRelay(appRelay: AppRelay): SocketRelay
}