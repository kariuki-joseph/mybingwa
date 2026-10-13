package com.onebingwa.app.devices.application.ports.outbound

import com.onebingwa.app.devices.domain.model.Device

interface DeviceLocalStorePort {
    fun get(): Device?

    fun save(device: Device)

    fun clear()
}
