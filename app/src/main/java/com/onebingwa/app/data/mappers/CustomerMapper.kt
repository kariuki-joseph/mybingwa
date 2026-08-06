package com.onebingwa.app.data.mappers

import com.onebingwa.app.data.local.entity.CustomerEntity
import com.onebingwa.app.domain.customers.model.Customer
import java.util.UUID

fun CustomerEntity.toDomain(): Customer {
    return Customer(
        id = this.id,
        stableId = stableId?.let { UUID.fromString(it) },
        name = this.name,
        phone = this.phone,
        accountBalance = this.accountBalance,
        lastPurchaseTime = this.lastPurchaseTime,
        isSavedInContacts = this.isSavedInContacts,
        isBlackListed = this.isBlackListed,
        e164 = this.e164,
        contactLookupKey = this.contactLookupKey,
        nameSearchKey = this.nameSearchKey,
    )
}

fun Customer.toEntity(): CustomerEntity {
    return CustomerEntity(
        id = this.id,
        stableId = this.stableId?.toString(),
        name = this.name,
        phone = this.phone,
        accountBalance = this.accountBalance,
        lastPurchaseTime = this.lastPurchaseTime,
        isSavedInContacts = this.isSavedInContacts,
        isBlackListed = this.isBlackListed,
        e164 = this.e164,
        contactLookupKey = this.contactLookupKey,
        nameSearchKey = this.nameSearchKey,
    )
}
