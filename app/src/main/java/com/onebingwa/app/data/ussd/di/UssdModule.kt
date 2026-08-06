package com.onebingwa.app.data.ussd.di

import com.onebingwa.app.data.ussd.repository.InMemoryOfferSession
import com.onebingwa.app.domain.ussd.repository.OfferSession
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