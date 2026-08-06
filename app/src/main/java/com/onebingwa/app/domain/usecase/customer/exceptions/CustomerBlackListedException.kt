package com.onebingwa.app.domain.usecase.customer.exceptions

import com.onebingwa.app.domain.customers.model.Customer

class CustomerBlackListedException(val customer: Customer) : Exception(
    "Customer ${customer.name} with phone number ${customer.phone} is blacklisted."
)