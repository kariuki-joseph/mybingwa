package com.example.bingwahybrid.domain.customers.exceptions

class CustomerNotFoundException(
    val phone: String,
) : Exception("Customer not found for phone $phone")
