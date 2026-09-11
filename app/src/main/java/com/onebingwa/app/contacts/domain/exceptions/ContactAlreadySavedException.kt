package com.onebingwa.app.contacts.domain.exceptions

class ContactAlreadySavedException(
    phone: String,
) : Exception("Contact $phone is already saved in the phone book")