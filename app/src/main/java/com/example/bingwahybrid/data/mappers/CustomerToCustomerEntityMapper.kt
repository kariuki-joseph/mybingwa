package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.local.entity.CustomerEntity
import com.example.bingwahybrid.domain.customers.model.Customer

fun Customer.toEntity(): CustomerEntity {
    return CustomerEntity(
        id = this.id,
        stableId = this.stableId?.toString(),
        name = this.name,
        phone = this.phone,
        accountBalance = this.accountBalance,
        lastPurchaseTime = this.lastPurchaseTime,
        isSavedInContacts = this.isSavedInContacts,
        isBlackListed = this.isBlackListed
    )
}