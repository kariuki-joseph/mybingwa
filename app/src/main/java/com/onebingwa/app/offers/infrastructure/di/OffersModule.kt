package com.onebingwa.app.offers.infrastructure.di

import com.onebingwa.app.offers.domain.port.inbound.OffersPort
import com.onebingwa.app.offers.domain.port.outbound.OfferStorePort
import com.onebingwa.app.offers.domain.port.outbound.OfferTransitionRulePort
import com.onebingwa.app.offers.domain.port.outbound.OfferVerificationPort
import com.onebingwa.app.offers.infrastructure.adapter.OfferTransitionRuleAdapter
import com.onebingwa.app.offers.infrastructure.adapter.OfferVerificationAdapter
import com.onebingwa.app.offers.infrastructure.adapter.OffersAdapter
import com.onebingwa.app.offers.infrastructure.adapter.RoomOfferStoreAdapter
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
    abstract fun bindOfferStorePort(impl: RoomOfferStoreAdapter): OfferStorePort

    @Binds
    @Singleton
    abstract fun bindOfferVerificationPort(impl: OfferVerificationAdapter): OfferVerificationPort

    @Binds
    @Singleton
    abstract fun bindOfferTransitionRulePort(
        impl: OfferTransitionRuleAdapter,
    ): OfferTransitionRulePort
}
