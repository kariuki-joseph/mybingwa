package com.onebingwa.app.testutil.fixtures

import com.onebingwa.app.contacts.domain.model.DeviceContact
import com.onebingwa.app.transactions.domain.model.TransactionParty
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.sms.domain.model.MpesaMessage
import java.util.UUID

object CommonFixtures {
    fun customer(
        phone: String = "0712345678",
        name: String = "John Doe",
    ): TransactionParty = TransactionParty.of(phone, name)

    fun transaction(
        customer: TransactionParty = customer(),
        offer: com.onebingwa.app.offers.domain.model.Offer? = OfferFixtures.dataOffer(),
        status: TransactionStatus = TransactionStatus.SCHEDULED,
        amount: Int = offer?.price ?: 100,
        id: UUID = UUID.randomUUID(),
        type: TransactionType = TransactionType.MPESA,
    ): Transaction = Transaction.reconstitute(
        id = id,
        amount = amount,
        status = status,
        customer = customer,
        offer = offer,
        type = type,
    )

    fun mpesaSms(
        mpesaCode: String = "ABC123",
        amount: Int = 100,
        message: String = "You have received Ksh$amount.00 from John 0712345678",
    ): MpesaMessage = MpesaMessage(
        mpesaCode = mpesaCode,
        senderName = "John",
        senderPhone = "0712345678",
        amount = amount,
        message = message,
        time = System.currentTimeMillis(),
    )

    fun deviceContact(
        displayName: String = "Jane Doe",
        phone: String = "0712345678",
    ): DeviceContact = DeviceContact(
        displayName = displayName,
        rawNumber = phone,
        formattedNationalPhone = phone,
        e164 = "+254712345678",
        contactLookupKey = "lookup-key",
    )
}
