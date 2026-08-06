package com.onebingwa.app.domain.contacts.repository

import com.onebingwa.app.domain.contacts.model.DeviceContact

interface DeviceContactsRepository {
    suspend fun readPhoneContacts(): List<DeviceContact>
}
