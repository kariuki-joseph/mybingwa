package com.example.bingwahybrid.domain.repository

import com.example.bingwahybrid.domain.model.Customer

interface CustomerRepository {

    suspend fun insertCustomer(customer: Customer)

    suspend fun getCustomerById(id: Int): Customer?
}