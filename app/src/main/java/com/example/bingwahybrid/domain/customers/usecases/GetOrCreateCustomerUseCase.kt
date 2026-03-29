package com.example.bingwahybrid.domain.customers.usecases

import com.example.bingwahybrid.domain.customers.exceptions.UnmaskNumberException
import com.example.bingwahybrid.domain.customers.model.Customer
import com.example.bingwahybrid.domain.customers.repository.CustomerRepository
import com.example.bingwahybrid.domain.utils.appCustomerPhoneFromNormalizedE164
import com.example.bingwahybrid.domain.utils.deriveKenyaE164FromNationalTenDigit
import com.example.bingwahybrid.domain.utils.formatPhoneToTenDigits
import com.example.bingwahybrid.domain.utils.normalizeE164ForLedger
import com.example.bingwahybrid.domain.utils.normalizeNameSearchKey
import java.util.UUID
import javax.inject.Inject

class GetOrCreateCustomerUseCase @Inject constructor(
    private val customerRepository: CustomerRepository,
) {
    suspend operator fun invoke(
        phone: String,
        name: String,
        e164: String? = null,
        contactLookupKey: String? = null,
        nameSearchKey: String? = null,
        applyExternalContactUpdates: Boolean = false,
    ): Customer {
        val normalizedE164 = e164?.trim()?.takeIf { it.isNotBlank() }?.let { normalizeE164ForLedger(it) }
        val formattedPhone = if (applyExternalContactUpdates) {
            if (normalizedE164 != null) appCustomerPhoneFromNormalizedE164(normalizedE164) else phone.trim()
        } else {
            formatPhoneToTenDigits(phone)
        }
        val resolvedNameSearchKey = nameSearchKey ?: normalizeNameSearchKey(name)
        val resolvedE164 = normalizedE164 ?: deriveKenyaE164FromNationalTenDigit(formattedPhone)

        if (isNumberMasked(formattedPhone)) {
            val phoneMask = formattedPhone.replace("*", "%")
            val parts = name.trim().split(" ")
            val firstName = parts.first()
            val lastName = parts.last()
            val namePattern = "$firstName % $lastName"
            val exactName = "$firstName $lastName"

            val maskedCustomer = customerRepository.findMaskedCustomer(
                phoneMask = phoneMask,
                namePattern = namePattern,
                exactName = exactName
            )

            return maskedCustomer ?: throw UnmaskNumberException()
        }

        if (customerRepository.isCustomerRegistered(formattedPhone)) {
            val existingCustomer = customerRepository.getCustomerByPhone(formattedPhone)

            if (existingCustomer.stableId == null) {
                val updatedWithStableId = existingCustomer.copy(stableId = UUID.randomUUID())
                customerRepository.updateCustomerInfo(updatedWithStableId)
                return updatedWithStableId
            }

            if (applyExternalContactUpdates) {
                val mergedName = name.trim()
                val mergedE164 = normalizedE164 ?: existingCustomer.e164 ?: resolvedE164
                val mergedLookup = contactLookupKey ?: existingCustomer.contactLookupKey
                val mergedSearchKey = resolvedNameSearchKey
                if (existingCustomer.name != mergedName ||
                    existingCustomer.e164 != mergedE164 ||
                    existingCustomer.contactLookupKey != mergedLookup ||
                    existingCustomer.nameSearchKey != mergedSearchKey
                ) {
                    val updated = existingCustomer.copy(
                        name = mergedName,
                        e164 = mergedE164,
                        contactLookupKey = mergedLookup,
                        nameSearchKey = mergedSearchKey,
                    )
                    customerRepository.updateCustomerInfo(updated)
                    return updated
                }
                return existingCustomer
            }

            if (existingCustomer.name == existingCustomer.phone && name != formattedPhone) {
                val updatedCustomer = existingCustomer.copy(
                    name = name,
                    e164 = existingCustomer.e164 ?: resolvedE164,
                    nameSearchKey = existingCustomer.nameSearchKey ?: resolvedNameSearchKey,
                )
                customerRepository.updateCustomerInfo(updatedCustomer)
                return updatedCustomer
            }

            return existingCustomer
        }

        val newCustomer = Customer(
            id = formattedPhone.hashCode(),
            stableId = UUID.randomUUID(),
            name = name,
            phone = formattedPhone,
            e164 = resolvedE164,
            contactLookupKey = contactLookupKey,
            nameSearchKey = resolvedNameSearchKey,
        )
        customerRepository.insertCustomer(newCustomer)
        return newCustomer
    }

    private fun isNumberMasked(phone: String): Boolean {
        return '*' in phone
    }
}
