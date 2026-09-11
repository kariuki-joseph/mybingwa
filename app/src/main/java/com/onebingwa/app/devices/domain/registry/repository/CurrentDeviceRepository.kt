package com.onebingwa.app.devices.domain.registry.repository

import com.onebingwa.app.devices.domain.registry.model.CurrentDevice
import kotlinx.coroutines.flow.StateFlow

interface CurrentDeviceRepository {
    val currentDevice: StateFlow<CurrentDevice>
    fun detectCurrentDevice()
}
