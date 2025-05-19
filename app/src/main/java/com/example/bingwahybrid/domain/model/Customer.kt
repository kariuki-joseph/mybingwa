package com.example.bingwahybrid.domain.model

data class Customer(
    val id: Int,
    val name: String,
    val phone: String,
    val accountBalance: Int = 0,
    val lastPurchaseTime: Long = System.currentTimeMillis(),
    val isSavedInContacts: Boolean = false,
    val isBlackListed: Boolean = false,
)