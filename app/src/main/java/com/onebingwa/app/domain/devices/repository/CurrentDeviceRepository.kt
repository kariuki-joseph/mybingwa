package com.onebingwa.app.domain.devices.repository

import com.onebingwa.app.domain.devices.model.CurrentDevice
import kotlinx.coroutines.flow.StateFlow

interface CurrentDeviceRepository {
    val currentDevice: StateFlow<CurrentDevice>
    fun detectCurrentDevice()
}
