package com.onebingwa.app.centrifugo.infrastructure.adapter

import com.onebingwa.app.ports.outbound.UssdDialPort
import com.onebingwa.app.transactions.domain.model.TransactionParty
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.offers.domain.enums.OfferType
import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.transactions.domain.usecases.CreateTransactionUseCase
import com.onebingwa.app.transactions.engine.DialUssdUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DialUssdAdapter @Inject constructor(
    private val createTransactionUseCase: CreateTransactionUseCase,
    private val dialUssdUseCase: DialUssdUseCase,
) : UssdDialPort {
    override suspend fun dial(ussdCode: String, simSlot: Int?) {
        val customer = TransactionParty.DEVICE
        // Ephemeral system offer (blank namespace → no Room FK). Do not auto-retry:
        // reschedule loads from DB without this in-memory offer.
        val systemOffer = Offer.create(
            id = UUID.randomUUID(),
            name = "Centrifugo USSD",
            ussdCode = ussdCode,
            price = 0,
            type = OfferType.VOICE,
            autoRetry = false,
            numberOfRetries = 0,
            autoRetryConnectionProblems = false,
            autoReschedule = false,
        )
        val transaction = Transaction.create(
            id = UUID.randomUUID(),
            amount = 0,
            customer = customer,
            mpesaMessage = "Unavailable: Reason - CentrifugoUssd",
            type = TransactionType.QUICK_DIAL,
            offer = systemOffer,
            recommendedSimForDialing = simSlot,
        )

        createTransactionUseCase(transaction)
        withContext(Dispatchers.Main) {
            dialUssdUseCase(transaction)
        }
    }
}
