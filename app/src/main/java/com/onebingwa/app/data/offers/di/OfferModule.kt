package com.onebingwa.app.data.offers.di

import com.onebingwa.app.data.offers.repository.OfferRepositoryImpl
import com.onebingwa.app.data.offers.repository.OfferTransitionRuleRepositoryImpl
import com.onebingwa.app.data.offers.repository.OfferVerificationRepositoryImpl
import com.onebingwa.app.domain.offers.repository.OfferRepository
import com.onebingwa.app.domain.offers.repository.OfferVerificationRepository
import com.onebingwa.app.domain.offers.workflows.repository.OfferTransitionRuleRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class OfferModule {
    @Binds
    @Singleton
    abstract fun bindOfferVerificationRepository(
        impl: OfferVerificationRepositoryImpl
    ): OfferVerificationRepository

    @Binds
    @Singleton
    abstract fun provideOfferRepository(
        impl: OfferRepositoryImpl
    ): OfferRepository

    @Binds
    @Singleton
    abstract fun bindOfferTransitionRuleRepository(
        impl: OfferTransitionRuleRepositoryImpl
    ): OfferTransitionRuleRepository
}
