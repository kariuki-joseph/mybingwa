package com.example.bingwahybrid.data.ussd.di

import com.example.bingwahybrid.data.ussd.repository.InMemoryOfferSession
import com.example.bingwahybrid.domain.ussd.repository.OfferSession
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class UssdModule {

    @Binds
    @Singleton
    abstract fun bindOfferSession(impl: InMemoryOfferSession): OfferSession
}