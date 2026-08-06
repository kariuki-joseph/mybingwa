package com.onebingwa.app.domain.contacts.model

data class DeviceContact(
    val displayName: String,
    val rawNumber: String,
    val formattedNationalPhone: String,
    val e164: String?,
    val contactLookupKey: String?,
)
