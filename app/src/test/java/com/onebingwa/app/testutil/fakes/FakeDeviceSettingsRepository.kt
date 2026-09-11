package com.onebingwa.app.testutil.fakes

import com.onebingwa.app.settings.domain.repository.DeviceSettingsRepository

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
