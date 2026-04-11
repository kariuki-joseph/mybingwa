package com.example.bingwahybrid.data.offers.di

import com.example.bingwahybrid.data.offers.repository.OfferRepositoryImpl
import com.example.bingwahybrid.data.offers.repository.OfferTransitionRuleRepositoryImpl
import com.example.bingwahybrid.data.offers.repository.OfferVerificationRepositoryImpl
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import com.example.bingwahybrid.domain.offers.repository.OfferVerificationRepository
import com.example.bingwahybrid.domain.offers.workflows.repository.OfferTransitionRuleRepository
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
