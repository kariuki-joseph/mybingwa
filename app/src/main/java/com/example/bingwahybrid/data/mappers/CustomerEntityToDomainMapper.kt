package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.local.entity.CustomerEntity
import com.example.bingwahybrid.domain.customers.model.Customer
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
        isBlackListed = this.isBlackListed
    )
}