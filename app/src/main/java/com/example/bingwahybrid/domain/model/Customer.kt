package com.example.bingwahybrid.domain.model

data class Customer(
    val id: Int,
    val name: String,
    val phone: String,
    val accountBalance: Int,
    val lastPurchaseTime: Long
)