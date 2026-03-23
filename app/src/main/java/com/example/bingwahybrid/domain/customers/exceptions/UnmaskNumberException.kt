package com.example.bingwahybrid.domain.customers.exceptions

class UnmaskNumberException(
    message: String = "Unable to unmask the customer's phone number. No matching record found."
) : Exception(message)