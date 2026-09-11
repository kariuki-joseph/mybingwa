package com.onebingwa.app.transactions.ussd.infrastructure.di

import com.onebingwa.app.transactions.ussd.domain.repository.OfferSession
import com.onebingwa.app.transactions.ussd.domain.repository.UssdSessionManager
import com.onebingwa.app.transactions.ussd.infrastructure.repository.InMemoryOfferSession
import com.onebingwa.app.transactions.ussd.infrastructure.repository.UssdSessionManagerImpl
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

    @Binds
    @Singleton
    abstract fun bindUssdSessionManager(
        impl: UssdSessionManagerImpl,
    ): UssdSessionManager
}
