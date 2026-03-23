package com.example.bingwahybrid.domain.usecase.customer.exceptions

import com.example.bingwahybrid.domain.customers.model.Customer

class CustomerBlackListedException(val customer: Customer) : Exception(
    "Customer ${customer.name} with phone number ${customer.phone} is blacklisted."
)