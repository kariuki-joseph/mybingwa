package com.onebingwa.app.centrifugo.infrastructure.adapter

import android.util.Log
import com.onebingwa.app.centrifugo.domain.port.outbound.SendMoneyPort
import com.onebingwa.app.domain.customers.usecases.GetOrCreateCustomerUseCase
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.domain.model.Transaction
import com.onebingwa.app.domain.transactions.engine.DialUssdUseCase
import com.onebingwa.app.domain.transactions.repository.TransactionRepository
import com.onebingwa.app.domain.transactions.usecases.CreateTransactionUseCase
import com.onebingwa.app.offers.domain.port.outbound.OfferStorePort
import com.onebingwa.app.offers.domain.port.outbound.OfferVerificationPort
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "Centrifugo.SendMoneyAdapter"

@Singleton
class SendMoneyAdapter @Inject constructor(
    private val offerVerificationRepository: OfferVerificationPort,
    private val offerRepository: OfferStorePort,
    private val getOrCreateCustomerUseCase: GetOrCreateCustomerUseCase,
    private val createTransactionUseCase: CreateTransactionUseCase,
    private val transactionRepository: TransactionRepository,
    private val dialUssdUseCase: DialUssdUseCase,
) : SendMoneyPort {

    private val inFlightTransferIds = ConcurrentHashMap.newKeySet<String>()

    override suspend fun send(
        offerCode: String,
        phone: String,
        amount: Int,
        transferId: String,
    ) {
        val id = transferId.trim()
        if (!inFlightTransferIds.add(id)) {
            Log.w(TAG, "Ignoring duplicate in-flight send_money transfer_id=$id")
            return
        }

        try {
            if (transactionRepository.getTransactionByMpesaCode(id) != null) {
                Log.w(TAG, "Ignoring already processed send_money transfer_id=$id")
                return
            }

            val verification = offerVerificationRepository.findByCode(offerCode)
                ?: throw Exception("No offer found for code \"$offerCode\"")

            val offer = offerRepository.getOffer(verification.namespace, verification.offerId)
                ?: offerRepository.getOfferById(verification.offerId, verification.namespace)
                ?: throw Exception("Offer for code \"$offerCode\" is not installed on this device")

            if (!offer.isVerified) {
                throw Exception("Offer \"$offerCode\" is not marked as verified")
            }

            val customer = getOrCreateCustomerUseCase(phone, phone)
            val transaction = Transaction(
                id = UUID.randomUUID(),
                mpesaCode = id,
                amount = amount,
                customer = customer,
                mpesaMessage = "Unavailable: Reason - CentrifugoSendMoney",
                type = TransactionType.QUICK_DIAL,
                offer = offer,
            )

            try {
                createTransactionUseCase(transaction)
            } catch (e: Exception) {
                if (transactionRepository.getTransactionByMpesaCode(id) != null) {
                    Log.w(TAG, "Ignoring duplicate send_money transfer_id=$id")
                    return
                }
                throw e
            }

            Log.i(
                TAG,
                "Sending money transfer_id=$id offer=$offerCode amount=$amount phone=$phone",
            )
            withContext(Dispatchers.Main) {
                dialUssdUseCase(transaction)
            }
        } finally {
            inFlightTransferIds.remove(id)
        }
    }
}