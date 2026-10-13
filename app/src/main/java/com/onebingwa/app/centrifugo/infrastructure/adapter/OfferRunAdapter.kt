package com.onebingwa.app.centrifugo.infrastructure.adapter

import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.offers.application.ports.outbound.OfferRunPort
import com.onebingwa.app.offers.application.ports.outbound.OfferStorePort
import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.transactions.domain.usecases.CreateTransactionUseCase
import com.onebingwa.app.transactions.engine.DialUssdUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OfferRunAdapter @Inject constructor(
    private val offerRepository: OfferStorePort,
    private val createTransactionUseCase: CreateTransactionUseCase,
    private val dialUssdUseCase: DialUssdUseCase,
) : OfferRunPort {

    override suspend fun run(
        offerCode: String,
        phoneNumbers: List<String>,
        amount: Int?,
        namespace: String,
        remoteTransactionId: UUID?,
        commandId: String?,
    ) {
        val offer = offerRepository.findByCode(offerCode, namespace)
            ?: throw Exception("No offer found for code \"$offerCode\" in namespace \"$namespace\"")

        val phones = phoneNumbers.map { it.trim() }.filter { it.isNotBlank() }.distinct()
        if (phones.isEmpty()) {
            throw Exception("No phone numbers provided")
        }

        phones.forEachIndexed { index, phone ->
            // One server transaction id is shared; attach only to the first local row.
            val serverId = if (index == 0) remoteTransactionId else null
            val assignmentId = if (index == 0) commandId else null
            val transaction = Transaction.create(
                namespace = namespace,
                type = TransactionType.TILL,
                offer = offer,
                remoteTransactionId = serverId,
                commandId = assignmentId,
            )
            createTransactionUseCase(transaction)
            withContext(Dispatchers.Main) {
                dialUssdUseCase(transaction, phone = phone, amount = amount)
            }
        }
    }
}
