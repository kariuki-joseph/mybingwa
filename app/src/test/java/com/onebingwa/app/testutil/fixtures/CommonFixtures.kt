package com.onebingwa.app.testutil.fixtures

import com.onebingwa.app.domain.auth.models.Agent
import com.onebingwa.app.domain.auth.models.AuthDetails
import com.onebingwa.app.domain.auth.models.AuthToken
import com.onebingwa.app.domain.contacts.model.DeviceContact
import com.onebingwa.app.domain.customers.model.Customer
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.domain.model.Transaction
import com.onebingwa.app.domain.sitelink.enums.SiteLinkAccountType
import com.onebingwa.app.domain.sitelink.model.SiteLink
import com.onebingwa.app.domain.sms.model.MpesaMessage
import java.util.UUID

object CommonFixtures {
    fun agent(
        id: UUID = UUID.randomUUID(),
        email: String = "agent@test.com",
    ): Agent = Agent(
        id = id,
        firstName = "Test",
        lastName = "Agent",
        phoneNumber = "0712345678",
        email = email,
        pin = "1234",
    )

    fun authDetails(agent: Agent = agent()): AuthDetails = AuthDetails(
        agent = agent,
        token = "access-token",
        refreshToken = "refresh-token",
    )

    fun authToken(): AuthToken = AuthToken(
        accessToken = "access-token",
        refreshToken = "refresh-token",
    )

    fun customer(
        phone: String = "0712345678",
        name: String = "John Doe",
        id: Int = phone.hashCode(),
        stableId: UUID? = UUID.randomUUID(),
        accountBalance: Int = 0,
    ): Customer = Customer(
        id = id,
        stableId = stableId,
        name = name,
        phone = phone,
        accountBalance = accountBalance,
    )

    fun transaction(
        customer: Customer = customer(),
        offer: com.onebingwa.app.offers.domain.model.Offer? = OfferFixtures.dataOffer(),
        status: TransactionStatus = TransactionStatus.SCHEDULED,
        amount: Int = offer?.price ?: 100,
        id: UUID = UUID.randomUUID(),
        type: TransactionType = TransactionType.MPESA,
    ): Transaction = Transaction(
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

    fun siteLink(
        id: String = "link-1",
        isActive: Boolean = false,
    ): SiteLink = SiteLink(
        id = id,
        siteName = "Test Site",
        url = "https://example.com",
        accountNumber = "123456",
        accountType = SiteLinkAccountType.TILL,
        isActive = isActive,
        username = "user",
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
