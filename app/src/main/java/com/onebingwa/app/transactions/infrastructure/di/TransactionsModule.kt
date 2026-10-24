package com.onebingwa.app.transactions.infrastructure.di

import com.onebingwa.app.commandcentre.domain.handler.PrioritizedCommandHandler
import com.onebingwa.app.commandcentre.domain.handler.PrioritizedEventHandler
import com.onebingwa.app.outbox.application.ports.outbound.OutboxDeliveryPort
import com.onebingwa.app.outbox.application.ports.outbound.OutboxLeaseCoordinationPort
import com.onebingwa.app.transactions.application.ports.outbound.ActiveJobLeasePort
import com.onebingwa.app.transactions.application.ports.outbound.LostLeaseAbandonPort
import com.onebingwa.app.transactions.application.service.AbandonLostLease
import com.onebingwa.app.transactions.domain.repository.OngoingTransactionsRepository
import com.onebingwa.app.transactions.domain.repository.TransactionRepository
import com.onebingwa.app.transactions.infrastructure.adapters.inbound.websocket.DeleteTransactionCommandHandler
import com.onebingwa.app.transactions.infrastructure.adapters.inbound.websocket.JobAvailableEventHandler
import com.onebingwa.app.transactions.infrastructure.adapters.inbound.websocket.ProcessTransactionCommandHandler
import com.onebingwa.app.transactions.infrastructure.adapters.inbound.websocket.SendMoneyCommandHandler
import com.onebingwa.app.transactions.infrastructure.adapters.inbound.websocket.UssdCommandHandler
import com.onebingwa.app.transactions.infrastructure.adapters.inbound.websocket.UssdRunCommandHandler
import com.onebingwa.app.transactions.infrastructure.adapters.outbound.ActiveJobLeaseAdapter
import com.onebingwa.app.transactions.infrastructure.adapters.outbound.OutboxLeaseCoordinationAdapter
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
    abstract fun bindActiveJobLeasePort(
        impl: ActiveJobLeaseAdapter,
    ): ActiveJobLeasePort

    @Singleton
    @Binds
    abstract fun bindLostLeaseAbandonPort(
        impl: AbandonLostLease,
    ): LostLeaseAbandonPort

    @Singleton
    @Binds
    abstract fun bindOutboxDeliveryPort(
        impl: HttpTransactionProgressAdapter,
    ): OutboxDeliveryPort

    @Singleton
    @Binds
    abstract fun bindOutboxLeaseCoordinationPort(
        impl: OutboxLeaseCoordinationAdapter,
    ): OutboxLeaseCoordinationPort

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
    abstract fun bindJobAvailableEventHandler(
        handler: JobAvailableEventHandler,
    ): PrioritizedEventHandler

    @Binds
    @IntoSet
    abstract fun bindTransactionDeleteCommandHandler(
        handler: DeleteTransactionCommandHandler,
    ): PrioritizedCommandHandler
}
