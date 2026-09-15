package com.onebingwa.app.devices.domain.model

/**
 * Named device identity claimed or joined for this install.
 * [id] is the server UUID; [slug] is the stable public handle used online.
 */
class Device private constructor(
    val id: String,
    val slug: String,
    val displayName: String,
) {
    fun rename(newName: String): Device {
        val trimmed = newName.trim()
        require(trimmed.isNotEmpty()) { "Device display name must not be blank" }
        if (trimmed == displayName) return this
        return Device(id = id, slug = slug, displayName = trimmed)
    }

    fun copy(
        id: String = this.id,
        slug: String = this.slug,
        displayName: String = this.displayName,
    ): Device = Device(id = id, slug = slug, displayName = displayName)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Device) return false
        return id == other.id && slug == other.slug && displayName == other.displayName
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = 31 * result + slug.hashCode()
        result = 31 * result + displayName.hashCode()
        return result
    }

    override fun toString(): String = "Device(id=$id, slug=$slug, displayName=$displayName)"

    companion object {
        fun create(id: String, slug: String, displayName: String): Device {
            val normalizedId = id.trim()
            val normalizedSlug = slug.trim()
            val normalizedName = displayName.trim()
            require(normalizedId.isNotEmpty()) { "Device requires an id" }
            require(normalizedSlug.isNotEmpty()) { "Device requires a slug" }
            require(normalizedName.isNotEmpty()) { "Device requires a displayName" }
            return Device(
                id = normalizedId,
                slug = normalizedSlug,
                displayName = normalizedName,
            )
        }

        fun reconstitute(id: String, slug: String, displayName: String): Device =
            Device(
                id = id,
                slug = slug,
                displayName = displayName,
            )
    }
}
