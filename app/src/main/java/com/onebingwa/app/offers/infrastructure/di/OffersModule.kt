package com.onebingwa.app.offers.infrastructure.di

import com.onebingwa.app.offers.infrastructure.adapter.OffersAdapter
import com.onebingwa.app.offers.infrastructure.adapter.SecureOfferStoreAdapter
import com.onebingwa.app.ports.inbound.OffersPort
import com.onebingwa.app.ports.outbound.OfferStorePort
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class OffersModule {

    @Binds
    @Singleton
    abstract fun bindOffersPort(impl: OffersAdapter): OffersPort

    @Binds
    @Singleton
    abstract fun bindOfferStorePort(impl: SecureOfferStoreAdapter): OfferStorePort
}
