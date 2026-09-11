package com.onebingwa.app.subscriptions.infrastructure.di

import com.onebingwa.app.subscriptions.domain.repository.SubscriptionRepository
import com.onebingwa.app.subscriptions.infrastructure.stub.NoOpSubscriptionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Binds subscription ports. Local persistence/adapters were removed; only a no-op
 * [SubscriptionRepository] remains so existing callers (account health, KPI, token
 * validation) still resolve. SIM slot resolution lives in [SubscriptionIdFetcherUseCase].
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class SubscriptionsModule {

    @Binds
    @Singleton
    abstract fun bindSubscriptionRepository(
        impl: NoOpSubscriptionRepository,
    ): SubscriptionRepository
}
