package com.onebingwa.app.devices.domain.model

import java.util.Locale

/**
 * Memorable device identity (e.g. otter-7k)
 */
class DeviceId private constructor(val value: String) {

    fun toChannel(): String = "device:$value"

    override fun equals(other: Any?): Boolean =
        other is DeviceId && value == other.value

    override fun hashCode(): Int = value.hashCode()

    override fun toString(): String = value

    companion object {
        fun parse(raw: String): DeviceId {
            val normalized = raw.trim().lowercase(Locale.ROOT)
            if (normalized.isEmpty()) {
                throw InvalidDeviceIdException()
            }
            return DeviceId(normalized)
        }
    }
}

class InvalidDeviceIdException :
    IllegalArgumentException("Device id is blank")
