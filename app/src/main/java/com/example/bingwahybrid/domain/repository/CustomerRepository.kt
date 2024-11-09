package com.example.bingwahybrid.domain.repository

import com.example.bingwahybrid.domain.model.Customer

interface CustomerRepository {

    suspend fun insertCustomer(customer: Customer)

    suspend fun getAllCustomers(): List<Customer>

    suspend fun getCustomerById(id: Int): Customer

    suspend fun getCustomerByPhone(phone: String): Customer

    suspend fun isCustomerRegistered(phone: String): Boolean

    suspend fun updateCustomerBalance(customer: Customer, newBalance: Int)

    suspend fun updateLastPurchaseTime(customer: Customer, lastPurchaseTime: Long)
}
