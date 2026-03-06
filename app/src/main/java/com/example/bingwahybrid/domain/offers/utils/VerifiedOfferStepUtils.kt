package com.example.bingwahybrid.domain.offers.utils

import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.offers.model.VerifiedOfferStep

fun VerifiedOfferStep.processDynamicInput(transaction: Transaction): String? {
    if (inputKey == null) return null
    
    return when (inputKey) {
        "BH" -> transaction.customer.phone
        else -> null
    }
}
