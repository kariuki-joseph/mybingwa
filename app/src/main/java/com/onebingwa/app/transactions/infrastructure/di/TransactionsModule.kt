package com.onebingwa.app.transactions.infrastructure.di

import com.onebingwa.app.transactions.infrastructure.repository.OngoingTransactionsRepositoryImpl
import com.onebingwa.app.transactions.infrastructure.repository.TransactionRepositoryImpl
import com.onebingwa.app.transactions.domain.repository.OngoingTransactionsRepository
import com.onebingwa.app.transactions.domain.repository.TransactionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class TransactionsModule {
    @Singleton
    @Binds
    abstract fun bindTransactionRepository(
        impl: TransactionRepositoryImpl,
    ): TransactionRepository

    @Singleton
    @Binds
    abstract fun bindOngoingTransactionsRepository(
        impl: OngoingTransactionsRepositoryImpl,
    ): OngoingTransactionsRepository
}
