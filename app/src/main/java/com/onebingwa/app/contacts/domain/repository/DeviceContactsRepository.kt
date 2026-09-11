package com.onebingwa.app.contacts.domain.repository

import com.onebingwa.app.contacts.domain.model.DeviceContact

interface DeviceContactsRepository {
    suspend fun readPhoneContacts(): List<DeviceContact>
}
