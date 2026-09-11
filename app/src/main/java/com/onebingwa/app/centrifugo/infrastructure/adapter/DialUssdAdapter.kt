package com.onebingwa.app.centrifugo.infrastructure.adapter

import com.onebingwa.app.centrifugo.domain.port.outbound.UssdDialPort
import com.onebingwa.app.domain.customers.usecases.GetOrCreateCustomerUseCase
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.domain.model.Transaction
import com.onebingwa.app.offers.domain.enums.OfferType
import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.domain.transactions.engine.DialUssdUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DialUssdAdapter @Inject constructor(
    private val getOrCreateCustomerUseCase: GetOrCreateCustomerUseCase,
    private val dialUssdUseCase: DialUssdUseCase,
) : UssdDialPort {
    override suspend fun dial(ussdCode: String, simSlot: Int?) {
        val customer = getOrCreateCustomerUseCase("0000000000", "0000000000")
        val systemOffer = Offer(
            id = UUID.randomUUID(),
            name = "Centrifugo USSD",
            ussdCode = ussdCode,
            price = 0,
            type = OfferType.VOICE,
        )
        val transaction = Transaction(
            id = UUID.randomUUID(),
            amount = 0,
            customer = customer,
            mpesaMessage = "Unavailable: Reason - CentrifugoUssd",
            type = TransactionType.QUICK_DIAL,
            offer = systemOffer,
            recommendedSimForDialing = simSlot,
        )

        withContext(Dispatchers.Main) {
            dialUssdUseCase(transaction)
        }
    }
}
