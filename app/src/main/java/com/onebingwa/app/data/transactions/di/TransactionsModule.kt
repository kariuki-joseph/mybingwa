package com.onebingwa.app.data.transactions.di

import com.onebingwa.app.data.transactions.repository.OngoingTransactionsRepositoryImpl
import com.onebingwa.app.data.transactions.repository.TransactionRepositoryImpl
import com.onebingwa.app.domain.transactions.repository.OngoingTransactionsRepository
import com.onebingwa.app.domain.transactions.repository.TransactionRepository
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
