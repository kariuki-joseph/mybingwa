package com.onebingwa.app.domain.usecase.customer.exceptions

class CustomerAlreadySavedInPhoneBookException(
    val phone: String
) : Exception("Customer with phone $phone is already saved in phonebook.")