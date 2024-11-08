package com.example.bingwahybrid.presentation.dto

import com.example.bingwahybrid.data.model.Customer
import com.example.bingwahybrid.data.model.Offer
import com.example.bingwahybrid.data.model.Transaction

data class TransactionDTO(
    val transaction: Transaction,
    val customer: Customer,
    val offer: Offer?
)