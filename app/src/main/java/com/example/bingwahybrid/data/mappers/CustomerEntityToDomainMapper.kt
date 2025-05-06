package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.local.entity.CustomerEntity
import com.example.bingwahybrid.domain.model.Customer

fun CustomerEntity.toDomain(): Customer {
    return Customer(
        id = this.id,
        name = this.name,
        phone = this.phone,
        accountBalance = this.accountBalance,
        lastPurchaseTime = this.lastPurchaseTime,
        isSavedInContacts = this.isSavedInContacts,
        isBlackListed = this.isBlackListed
    )
}