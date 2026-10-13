package com.onebingwa.app.transactions.infrastructure.di

import com.onebingwa.app.commandcentre.domain.handler.PrioritizedCommandHandler
import com.onebingwa.app.commandcentre.domain.handler.PrioritizedEventHandler
import com.onebingwa.app.transactions.application.ports.outbound.TransactionProgressPort
import com.onebingwa.app.transactions.domain.repository.OngoingTransactionsRepository
import com.onebingwa.app.transactions.domain.repository.TransactionRepository
import com.onebingwa.app.transactions.infrastructure.adapters.inbound.websocket.ProcessTransactionCommandHandler
import com.onebingwa.app.transactions.infrastructure.adapters.inbound.websocket.SendMoneyCommandHandler
import com.onebingwa.app.transactions.infrastructure.adapters.inbound.websocket.DeleteTransactionCommandHandler
import com.onebingwa.app.transactions.infrastructure.adapters.inbound.websocket.RetryTransactionCommandHandler
import com.onebingwa.app.transactions.infrastructure.adapters.inbound.websocket.TransactionRunCommandHandler
import com.onebingwa.app.transactions.infrastructure.adapters.inbound.websocket.UssdCommandHandler
import com.onebingwa.app.transactions.infrastructure.adapters.inbound.websocket.UssdRunCommandHandler
import com.onebingwa.app.transactions.infrastructure.adapters.inbound.websocket.WorkAvailableEventHandler
import com.onebingwa.app.transactions.infrastructure.adapters.outbound.http.HttpTransactionProgressAdapter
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

    @Singleton
    @Binds
    abstract fun bindTransactionProgressPort(
        impl: HttpTransactionProgressAdapter,
    ): TransactionProgressPort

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

    @Binds
    @IntoSet
    abstract fun bindWorkAvailableEventHandler(
        handler: WorkAvailableEventHandler,
    ): PrioritizedEventHandler

    @Binds
    @IntoSet
    abstract fun bindTransactionRunCommandHandler(
        handler: TransactionRunCommandHandler,
    ): PrioritizedCommandHandler

    @Binds
    @IntoSet
    abstract fun bindTransactionRetryCommandHandler(
        handler: RetryTransactionCommandHandler,
    ): PrioritizedCommandHandler

    @Binds
    @IntoSet
    abstract fun bindTransactionDeleteCommandHandler(
        handler: DeleteTransactionCommandHandler,
    ): PrioritizedCommandHandler
}
