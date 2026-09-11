package com.onebingwa.app.contacts.domain.model

data class DeviceContact(
    val displayName: String,
    val rawNumber: String,
    val formattedNationalPhone: String,
    val e164: String?,
    val contactLookupKey: String?,
)