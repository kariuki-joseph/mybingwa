package com.example.bingwahybrid.testutil.fakes

import com.example.bingwahybrid.domain.settings.repository.DeviceSettingsRepository

class FakeDeviceSettingsRepository : DeviceSettingsRepository {
    var autoTimeEnabled: Boolean = true
    var internetAvailable: Boolean = true

    fun reset() {
        autoTimeEnabled = true
        internetAvailable = true
    }

    override fun isAutoTimeEnabled(): Boolean = autoTimeEnabled

    override fun isInternetAvailable(): Boolean = internetAvailable
}
