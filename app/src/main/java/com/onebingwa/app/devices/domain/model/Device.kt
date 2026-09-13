package com.onebingwa.app.devices.domain.model

/**
 * Named device identity claimed or joined for this install.
 * [id] is the server/catalog identity; [deviceId] is the stable public handle used online.
 */
class Device private constructor(
    val id: String,
    val deviceId: String,
    val name: String,
) {
    fun rename(newName: String): Device {
        val trimmed = newName.trim()
        require(trimmed.isNotEmpty()) { "Device name must not be blank" }
        if (trimmed == name) return this
        return Device(id = id, deviceId = deviceId, name = trimmed)
    }

    fun copy(
        id: String = this.id,
        deviceId: String = this.deviceId,
        name: String = this.name,
    ): Device = Device(id = id, deviceId = deviceId, name = name)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Device) return false
        return id == other.id && deviceId == other.deviceId && name == other.name
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = 31 * result + deviceId.hashCode()
        result = 31 * result + name.hashCode()
        return result
    }

    override fun toString(): String = "Device(id=$id, deviceId=$deviceId, name=$name)"

    companion object {
        fun create(id: String, deviceId: String, name: String): Device {
            val normalizedId = id.trim()
            val normalizedDeviceId = deviceId.trim()
            val normalizedName = name.trim()
            require(normalizedId.isNotEmpty()) { "Device requires an id" }
            require(normalizedDeviceId.isNotEmpty()) { "Device requires a deviceId" }
            require(normalizedName.isNotEmpty()) { "Device requires a name" }
            return Device(
                id = normalizedId,
                deviceId = normalizedDeviceId,
                name = normalizedName,
            )
        }

        fun reconstitute(id: String, deviceId: String, name: String): Device =
            Device(
                id = id,
                deviceId = deviceId,
                name = name,
            )
    }
}
