package com.onebingwa.app.devices.infrastructure.registry.repository

import com.onebingwa.app.devices.domain.registry.model.CurrentDevice
import com.onebingwa.app.devices.domain.registry.repository.CurrentDeviceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

class CurrentDeviceRepositoryImpl : CurrentDeviceRepository {
    private val _variant = MutableStateFlow(CurrentDevice())
    override val currentDevice: StateFlow<CurrentDevice> = _variant

    override fun detectCurrentDevice() {
        _variant.update {
            CurrentDevice(
                isMIUI = getSystemProperty("ro.miui.ui.version.name").trim().isNotEmpty(),
                isEMUI = getSystemProperty("ro.build.version.emui").trim().isNotEmpty(),
                isFuntouch = getSystemProperty("ro.vivo.os.version").trim().isNotEmpty(),
                isOneUI = getSystemProperty("ro.build.version.oneui").trim().isNotEmpty(),
                isVivo = android.os.Build.MANUFACTURER.trim().equals("vivo", ignoreCase = true),
                isXiaomi = android.os.Build.MANUFACTURER.trim().equals("xiaomi", ignoreCase = true),
                isSamsung = android.os.Build.MANUFACTURER.trim()
                    .equals("samsung", ignoreCase = true)
            )
        }
    }

    private fun getSystemProperty(prop: String): String {
        return try {
            Runtime.getRuntime().exec("getprop $prop")
                .inputStream.bufferedReader().use { it.readLine()?.trim() ?: "" }
        } catch (e: Exception) {
            ""
        }
    }
}
