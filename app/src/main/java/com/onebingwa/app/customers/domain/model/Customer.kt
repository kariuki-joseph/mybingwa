package com.onebingwa.app.customers.domain.model

import com.onebingwa.app.domain.utils.formatPhoneToTenDigits
import java.util.UUID

/**
 * Global customer identity (name + phone). Not scoped to a cluster —
 * namespaced [com.onebingwa.app.transactions.domain.model.Transaction]s relate to this.
 */
class Customer private constructor(
    val id: UUID,
    val name: String,
    val phone: String,
) {
    fun copy(
        id: UUID = this.id,
        name: String = this.name,
        phone: String = this.phone,
    ): Customer = reconstitute(id = id, name = name, phone = phone)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Customer) return false
        return id == other.id && name == other.name && phone == other.phone
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = 31 * result + name.hashCode()
        result = 31 * result + phone.hashCode()
        return result
    }

    companion object {
        fun create(phone: String, name: String = phone): Customer {
            val formattedPhone = normalizePhone(phone)
            require(formattedPhone.isNotBlank()) { "Customer phone cannot be blank" }
            val resolvedName = name.trim().ifEmpty { formattedPhone }
            return Customer(
                id = UUID.randomUUID(),
                name = resolvedName,
                phone = formattedPhone,
            )
        }

        fun reconstitute(id: UUID, name: String, phone: String): Customer {
            val formattedPhone = normalizePhone(phone)
            return Customer(
                id = id,
                name = name.trim().ifEmpty { formattedPhone },
                phone = formattedPhone,
            )
        }

        private fun normalizePhone(phone: String): String {
            val trimmed = phone.trim()
            if (trimmed.isEmpty()) return trimmed
            return if ('*' in trimmed) trimmed else formatPhoneToTenDigits(trimmed)
        }
    }
}
