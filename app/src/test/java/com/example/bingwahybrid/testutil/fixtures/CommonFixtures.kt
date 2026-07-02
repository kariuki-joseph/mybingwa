package com.example.bingwahybrid.testutil.fixtures

import com.example.bingwahybrid.domain.auth.models.Agent
import com.example.bingwahybrid.domain.auth.models.AuthDetails
import com.example.bingwahybrid.domain.auth.models.AuthToken
import com.example.bingwahybrid.domain.contacts.model.DeviceContact
import com.example.bingwahybrid.domain.customers.model.Customer
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.enums.TransactionType
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.sitelink.enums.SiteLinkAccountType
import com.example.bingwahybrid.domain.sitelink.model.SiteLink
import com.example.bingwahybrid.domain.sms.model.MpesaMessage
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
        offer: com.example.bingwahybrid.domain.offers.model.Offer? = OfferFixtures.dataOffer(),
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
