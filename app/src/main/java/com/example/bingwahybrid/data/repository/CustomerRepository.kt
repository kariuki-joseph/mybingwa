package com.example.bingwahybrid.data.repository

import com.example.bingwahybrid.data.models.Customer

interface CustomerRepository {

    suspend fun insertCustomer(customer: Customer)

    suspend fun getCustomerById(id: Int): Customer?
}