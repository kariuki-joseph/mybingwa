package com.example.bingwahybrid.data.customers.repository

import com.example.bingwahybrid.domain.customers.exceptions.InvalidCustomerNameException
import com.example.bingwahybrid.domain.customers.repository.CustomerNamePolicy
import javax.inject.Inject

class DatabaseCustomerNamePolicy @Inject constructor() :
    CustomerNamePolicy {
    override fun validate(customerName: String) {
        if (invalidNames.any { it.equals(customerName.trim(), ignoreCase = true) }) {
            throw InvalidCustomerNameException(customerName)
        }
    }

    companion object {
        private val invalidNames = setOf("Unknown")
    }
}