package com.example.bingwahybrid.domain.contacts.repository

import com.example.bingwahybrid.domain.contacts.model.DeviceContact

interface DeviceContactsRepository {
    suspend fun readPhoneContacts(): List<DeviceContact>
}
