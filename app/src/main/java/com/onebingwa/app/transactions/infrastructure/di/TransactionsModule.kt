package com.onebingwa.app.transactions.infrastructure.di

import com.onebingwa.app.commands.domain.handler.PrioritizedCommandHandler
import com.onebingwa.app.transactions.domain.repository.OngoingTransactionsRepository
import com.onebingwa.app.transactions.domain.repository.TransactionRepository
import com.onebingwa.app.transactions.infrastructure.adapters.inbound.websocket.ProcessTransactionCommandHandler
import com.onebingwa.app.transactions.infrastructure.adapters.inbound.websocket.SendMoneyCommandHandler
import com.onebingwa.app.transactions.infrastructure.adapters.inbound.websocket.UssdCommandHandler
import com.onebingwa.app.transactions.infrastructure.adapters.inbound.websocket.UssdRunCommandHandler
import com.onebingwa.app.transactions.infrastructure.repository.OngoingTransactionsRepositoryImpl
import com.onebingwa.app.transactions.infrastructure.repository.TransactionRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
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

    @Binds
    @IntoSet
    abstract fun bindUssdCommandHandler(
        handler: UssdCommandHandler,
    ): PrioritizedCommandHandler

    @Binds
    @IntoSet
    abstract fun bindUssdRunCommandHandler(
        handler: UssdRunCommandHandler,
    ): PrioritizedCommandHandler

    @Binds
    @IntoSet
    abstract fun bindSendMoneyCommandHandler(
        handler: SendMoneyCommandHandler,
    ): PrioritizedCommandHandler

    @Binds
    @IntoSet
    abstract fun bindProcessTransactionCommandHandler(
        handler: ProcessTransactionCommandHandler,
    ): PrioritizedCommandHandler
}
