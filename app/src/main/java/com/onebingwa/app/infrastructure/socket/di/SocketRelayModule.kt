package com.onebingwa.app.infrastructure.socket.di

import com.onebingwa.app.domain.portal.AirtimeRelay
import com.onebingwa.app.domain.portal.AppRelay
import com.onebingwa.app.domain.portal.KpiRelay
import com.onebingwa.app.domain.portal.OfferRelay
import com.onebingwa.app.domain.portal.SocketRelay
import com.onebingwa.app.domain.portal.TransactionRelay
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