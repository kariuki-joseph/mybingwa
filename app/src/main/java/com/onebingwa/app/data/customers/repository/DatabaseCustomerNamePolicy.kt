package com.onebingwa.app.data.customers.repository

import com.onebingwa.app.domain.customers.exceptions.InvalidCustomerNameException
import com.onebingwa.app.domain.customers.repository.CustomerNamePolicy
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