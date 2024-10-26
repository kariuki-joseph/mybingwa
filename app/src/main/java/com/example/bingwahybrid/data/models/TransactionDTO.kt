package com.example.bingwahybrid.data.models

data class TransactionDTO(
    val transaction: Transaction,
    val customer: Customer,
    val offer: Offer?
)