package com.example.bingwahybrid.domain.customers.repository

import com.example.bingwahybrid.domain.customers.model.Customer
import kotlinx.coroutines.flow.Flow
import java.util.UUID

interface CustomerRepository {

    suspend fun insertCustomer(customer: Customer)

    fun getDefaultMaskedCustomer(): Customer

    suspend fun getAllCustomers(): List<Customer>

    suspend fun getCustomerById(id: Int): Customer

    suspend fun getCustomerByIdOrNull(id: Int): Customer?

    suspend fun getCustomerByStableId(stableId: UUID): Customer?
    suspend fun getCustomerByPhone(phone: String): Customer

    suspend fun getCustomerByPhoneOrNull(phone: String): Customer?

    suspend fun isCustomerRegistered(phone: String): Boolean

    suspend fun incrementAccountBalance(customer: Customer, amount: Int)

    suspend fun decrementAccountBalance(customer: Customer, amount: Int)

    suspend fun updateLastPurchaseTime(customer: Customer, lastPurchaseTime: Long)
    suspend fun updateCustomerInfo(customer: Customer)
    suspend fun updateCustomerNameByPhone(phone: String, newName: String)
    suspend fun deleteCustomer(customer: Customer)
    suspend fun isCustomerSavedInContacts(phone: String): Boolean
    suspend fun markCustomerAsSavedInContacts(phone: String)
    suspend fun addCustomerToBlackList(customer: Customer)
    suspend fun removeCustomerFromBlackList(customer: Customer)
    fun getBlackListedCustomers(): Flow<List<Customer>>
    suspend fun removeFromBlackList(customerPhone: String)
    suspend fun addToBlackList(customerPhone: String)
    fun searchCustomer(searchQuery: String): Flow<List<Customer>>

    fun observeCustomersDirectory(searchQuery: String): Flow<List<Customer>>

    suspend fun findMaskedCustomer(
        phoneMask: String,
        firstName: String,
        lastName: String
    ): Customer?
}