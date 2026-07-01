package com.example.bingwahybrid.data.customers.repository

import android.util.Log
import com.example.bingwahybrid.data.local.dao.CustomerDao
import com.example.bingwahybrid.data.mappers.toDomain
import com.example.bingwahybrid.data.mappers.toEntity
import com.example.bingwahybrid.domain.customers.model.Customer
import com.example.bingwahybrid.domain.customers.repository.CustomerNamePolicy
import com.example.bingwahybrid.domain.customers.repository.CustomerRepository
import com.example.bingwahybrid.domain.utils.formatPhoneToTenDigits
import com.example.bingwahybrid.domain.utils.normalizeNameSearchKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject

private const val TAG = "CustomerRepositoryImpl"

class CustomerRepositoryImpl @Inject constructor(
    private val customerDao: CustomerDao,
    private val customerNamePolicy: CustomerNamePolicy
) : CustomerRepository {
    override suspend fun insertCustomer(customer: Customer) {
        customerNamePolicy.validate(customer.name)
        customerDao.insert(customer.toEntity())
    }

    override fun getDefaultMaskedCustomer(): Customer {
        val maskedCustomerPhone = "0700***000"

        return Customer(
            id = maskedCustomerPhone.hashCode(),
            stableId = UUID.randomUUID(),
            phone = maskedCustomerPhone,
            name = "Unknown Customer"
        )
    }

    override suspend fun getAllCustomers(): List<Customer> {
        return customerDao.getAllCustomers().map { it.toDomain() }
    }

    override suspend fun getCustomerById(id: Int): Customer {
        return customerDao.getCustomerById(id).toDomain()
    }

    override suspend fun getCustomerByIdOrNull(id: Int): Customer? {
        return customerDao.getCustomerByIdOrNull(id)?.toDomain()
    }

    override suspend fun getCustomerByStableId(stableId: UUID): Customer? {
        return customerDao.getCustomerByStableId(stableId.toString())?.toDomain()
    }

    override suspend fun getCustomerByPhone(phone: String): Customer {
        return customerDao.getCustomerByPhone(phone).toDomain()
    }

    override suspend fun getCustomerByPhoneOrNull(phone: String): Customer? {
        return customerDao.getCustomerByPhoneOrNull(phone)?.toDomain()
    }

    override suspend fun isCustomerRegistered(phone: String): Boolean {
        return customerDao.getCustomerCount(phone) > 0
    }

    override suspend fun incrementAccountBalance(customer: Customer, amount: Int) {
        val existingBalance = customerDao.getCustomerById(customer.id).accountBalance
        customerDao.updateCustomerBalance(customer.id, (existingBalance + amount))
    }

    override suspend fun decrementAccountBalance(customer: Customer, amount: Int) {
        val existingBalance = customerDao.getCustomerById(customer.id).accountBalance
        customerDao.updateCustomerBalance(customer.id, (existingBalance - amount))
    }

    override suspend fun updateLastPurchaseTime(customer: Customer, lastPurchaseTime: Long) {
        customerDao.updateLastPurchaseTime(customer.id, lastPurchaseTime)
    }

    override suspend fun updateCustomerInfo(customer: Customer) {
        try {
            customerNamePolicy.validate(customer.name)
            customerDao.updateCustomerInfo(customer.toEntity())
        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            throw e
        }
    }

    override suspend fun updateCustomerNameByPhone(phone: String, newName: String) {
        val trimmedName = newName.trim()
        customerNamePolicy.validate(trimmedName)
        customerDao.updateCustomerNameByPhone(
            phone = phone,
            name = trimmedName,
            nameSearchKey = normalizeNameSearchKey(trimmedName),
        )
    }

    override suspend fun deleteCustomer(customer: Customer) {
        try {
            customerDao.deleteCustomer(customer.toEntity())
        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            throw e
        }
    }

    override suspend fun isCustomerSavedInContacts(phone: String): Boolean {
        try {
            return customerDao.getCustomerByPhone(phone).isSavedInContacts
        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            throw e
        }
    }

    override suspend fun markCustomerAsSavedInContacts(phone: String) {
        try {
            customerDao.markCustomerAsSavedInContacts(phone)
        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            throw e
        }
    }

    override suspend fun addCustomerToBlackList(customer: Customer) {
        try {
            customerDao.blackListCustomer(customer.phone)
        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            throw e
        }
    }

    override suspend fun removeCustomerFromBlackList(customer: Customer) {
        try {
            customerDao.unBlackListCustomer(customer.phone)
        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            throw e
        }
    }

    override fun getBlackListedCustomers(): Flow<List<Customer>> {
        return try {
            customerDao.getBlackListedCustomers().map { list ->
                list.map { it.toDomain() }
            }
        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            throw e
        }
    }

    override suspend fun removeFromBlackList(customerPhone: String) {
        try {
            customerDao.unBlackListCustomer(customerPhone)
        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            throw e
        }
    }

    override suspend fun addToBlackList(customerPhone: String) {
        try {
            customerDao.blackListCustomer(customerPhone)
        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            throw e
        }
    }

    override fun searchCustomer(searchQuery: String): Flow<List<Customer>> {
        try {
            return customerDao.searchCustomer(searchQuery).map { entity ->
                entity.map { it.toDomain() }
            }
        } catch (e: Exception) {
            Log.e(TAG, "searchTransaction", e)
            throw e
        }
    }

    override fun observeCustomersDirectory(searchQuery: String): Flow<List<Customer>> {
        val trimmed = searchQuery.trim()
        if (trimmed.isEmpty()) {
            return customerDao.observeAllCustomersOrdered().map { entities ->
                entities.map { it.toDomain() }
            }
        }

        val normalizedQuery = normalizeNameSearchKey(trimmed)
        val digitsOnly = trimmed.filter { it.isDigit() }
        val rawQuery = if (digitsOnly.length >= 3) {
            formatPhoneToTenDigits(digitsOnly)
        } else {
            trimmed
        }

        return customerDao.searchCustomersDirectory(
            rawQuery = rawQuery,
            normalizedQuery = normalizedQuery,
        ).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun findMaskedCustomer(
        phoneMask: String,
        firstName: String,
        lastName: String,
    ): Customer? {
        try {
            return customerDao.findBestMatch(phoneMask, firstName, lastName)?.toDomain()
        } catch (e: Exception) {
            Log.e(TAG, "findMaskedCustomer", e)
            throw e
        }
    }
}