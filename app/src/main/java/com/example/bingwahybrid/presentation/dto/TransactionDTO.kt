package com.example.bingwahybrid.presentation.dto

import com.example.bingwahybrid.domain.model.Customer
import com.example.bingwahybrid.domain.offers.model.Offer
import com.example.bingwahybrid.domain.model.Transaction

data class TransactionDTO(
    val transaction: Transaction,
    val customer: Customer,
    val offer: Offer?
)