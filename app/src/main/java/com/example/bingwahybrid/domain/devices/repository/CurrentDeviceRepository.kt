package com.example.bingwahybrid.domain.devices.repository

import com.example.bingwahybrid.domain.devices.model.CurrentDevice
import kotlinx.coroutines.flow.StateFlow

interface CurrentDeviceRepository {
    val currentDevice: StateFlow<CurrentDevice>
    fun detectCurrentDevice()
}
