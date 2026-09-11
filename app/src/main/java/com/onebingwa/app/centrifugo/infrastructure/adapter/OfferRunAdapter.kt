package com.onebingwa.app.centrifugo.infrastructure.adapter

import android.util.Log
import com.onebingwa.app.centrifugo.domain.port.outbound.OfferRunPort
import com.onebingwa.app.domain.customers.usecases.GetOrCreateCustomerUseCase
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.domain.model.Transaction
import com.onebingwa.app.offers.domain.port.outbound.OfferStorePort
import com.onebingwa.app.offers.domain.port.outbound.OfferVerificationPort
import com.onebingwa.app.domain.transactions.engine.DialUssdUseCase
import com.onebingwa.app.domain.transactions.usecases.CreateTransactionUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "Centrifugo.OfferRunAdapter"

@Singleton
class OfferRunAdapter @Inject constructor(
    private val offerVerificationRepository: OfferVerificationPort,
    private val offerRepository: OfferStorePort,
    private val getOrCreateCustomerUseCase: GetOrCreateCustomerUseCase,
    private val createTransactionUseCase: CreateTransactionUseCase,
    private val dialUssdUseCase: DialUssdUseCase,
) : OfferRunPort {

    override suspend fun run(
        offerCode: String,
        phoneNumbers: List<String>,
        amount: Int?,
    ) {
        val verification = offerVerificationRepository.findByCode(offerCode)
            ?: throw Exception("No offer found for code \"$offerCode\"")

        val offer = offerRepository.getOffer(verification.namespace, verification.offerId)
            ?: offerRepository.getOfferById(verification.offerId, verification.namespace)
            ?: throw Exception("Offer for code \"$offerCode\" is not installed on this device")

        if (!offer.isVerified) {
            throw Exception("Offer \"$offerCode\" is not marked as verified")
        }

        val dialAmount = amount?.takeIf { it >= 0 } ?: offer.price
        val phones = phoneNumbers.map { it.trim() }.filter { it.isNotBlank() }.distinct()
        if (phones.isEmpty()) {
            throw Exception("No phone numbers provided")
        }

        Log.i(
            TAG,
            "Running offer code=$offerCode offerId=${offer.id} amount=$dialAmount phones=${phones.size}",
        )

        for (phone in phones) {
            val customer = getOrCreateCustomerUseCase(phone, phone)
            val transaction = Transaction(
                id = UUID.randomUUID(),
                amount = dialAmount,
                customer = customer,
                mpesaMessage = "Unavailable: Reason - CentrifugoOfferRun",
                type = TransactionType.QUICK_DIAL,
                offer = offer,
            )
            createTransactionUseCase(transaction)
            withContext(Dispatchers.Main) {
                dialUssdUseCase(transaction)
            }
        }
    }
}
