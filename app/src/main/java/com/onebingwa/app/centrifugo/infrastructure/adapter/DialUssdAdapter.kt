package com.onebingwa.app.centrifugo.infrastructure.adapter

import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.offers.domain.model.OfferSettings
import com.onebingwa.app.transactions.application.ports.outbound.UssdDialPort
import com.onebingwa.app.worker.application.ports.outbound.WorkerCredentialPort
import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.transactions.domain.usecases.CreateTransactionUseCase
import com.onebingwa.app.transactions.engine.DialUssdUseCase
import com.onebingwa.app.worker.domain.currentNamespace
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DialUssdAdapter @Inject constructor(
    private val createTransactionUseCase: CreateTransactionUseCase,
    private val dialUssdUseCase: DialUssdUseCase,
    private val workerCredentialPort: WorkerCredentialPort,
) : UssdDialPort {
    override suspend fun dial(ussdCode: String, simSlot: Int?) {
        val systemOffer = Offer.create(
            id = UUID.randomUUID(),
            ussdCode = ussdCode,
            code = "system_dial",
            settings = OfferSettings.EMPTY,
        )

        val transaction = Transaction.create(
            namespace = workerCredentialPort.currentNamespace(),
            type = TransactionType.TILL,
            offer = systemOffer,
        )

        createTransactionUseCase(transaction)
        dialUssdUseCase(transaction)
    }
}
