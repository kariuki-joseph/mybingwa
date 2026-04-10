package com.example.bingwahybrid.domain.customers.usecases

import com.example.bingwahybrid.domain.customers.enums.CustomerSource
import com.example.bingwahybrid.domain.customers.exceptions.UnmaskNumberException
import com.example.bingwahybrid.domain.customers.model.Customer
import com.example.bingwahybrid.domain.customers.repository.CustomerRepository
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
        source: CustomerSource = CustomerSource.Other,
    ): Customer {
        val normalizedE164 =
            if (source == CustomerSource.PhonebookImport) {
                e164?.trim()?.takeIf { it.isNotBlank() }?.let { normalizeE164ForLedger(it) }
            } else {
                null
            }

        if (isNumberMasked(phone)) {
            val phoneMask = phone.replace("*", "%")
            val parts = name.trim().split(" ")
            val firstName = parts.first()
            val lastName = parts.last()

            val maskedCustomer = customerRepository.findMaskedCustomer(
                phoneMask = phoneMask,
                firstName = firstName,
                lastName = lastName,
            ) ?: throw UnmaskNumberException()

            val withStableId = ensureStableId(maskedCustomer)

            return when (source) {
                CustomerSource.MpesaTransaction ->
                    updateCustomerFromMpesaSender(withStableId, name)

                CustomerSource.PhonebookImport,
                CustomerSource.Other,
                    -> withStableId
            }
        }

        val formattedPhone = formatPhoneToTenDigits(phone)

        val resolvedNameSearchKey = nameSearchKey ?: normalizeNameSearchKey(name)
        val resolvedE164 = when (source) {
            CustomerSource.PhonebookImport ->
                normalizedE164 ?: deriveKenyaE164FromNationalTenDigit(formattedPhone)

            CustomerSource.MpesaTransaction,
            CustomerSource.Other,
                -> deriveKenyaE164FromNationalTenDigit(formattedPhone)
        }

        if (customerRepository.isCustomerRegistered(formattedPhone)) {
            val existingCustomer = customerRepository.getCustomerByPhone(formattedPhone)

            val withStableId = ensureStableId(existingCustomer)

            return when (source) {
                CustomerSource.MpesaTransaction ->
                    updateCustomerFromMpesaSender(withStableId, name)

                CustomerSource.PhonebookImport,
                CustomerSource.Other,
                    -> withStableId
            }
        }

        val newCustomer = Customer(
            id = formattedPhone.hashCode(),
            stableId = UUID.randomUUID(),
            name = name.trim().ifEmpty { formattedPhone },
            phone = formattedPhone,
            e164 = resolvedE164,
            contactLookupKey = contactLookupKey,
            nameSearchKey = resolvedNameSearchKey,
        )
        customerRepository.insertCustomer(newCustomer)
        return newCustomer
    }

    private suspend fun ensureStableId(customer: Customer): Customer {
        if (customer.stableId != null) return customer
        val updated = customer.copy(stableId = UUID.randomUUID())
        customerRepository.updateCustomerInfo(updated)
        return updated
    }

    private suspend fun updateCustomerFromMpesaSender(
        existingCustomer: Customer,
        name: String,
    ): Customer {
        val trimmed = name.trim()
        if (trimmed.isBlank()) return existingCustomer
        val keyNew = normalizeNameSearchKey(trimmed)
        val keyOld = normalizeNameSearchKey(existingCustomer.name)
        if (keyNew == keyOld) return existingCustomer

        val updated = existingCustomer.copy(
            name = trimmed,
            nameSearchKey = keyNew,
        )
        customerRepository.updateCustomerInfo(updated)
        return updated
    }

    private fun isNumberMasked(phone: String): Boolean = '*' in phone
}
