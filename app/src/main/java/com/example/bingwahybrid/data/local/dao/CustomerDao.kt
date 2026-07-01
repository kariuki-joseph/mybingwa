package com.example.bingwahybrid.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.bingwahybrid.data.local.entity.CustomerEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomerDao {
    @Insert
    suspend fun insert(customer: CustomerEntity)

    @Query("SELECT * FROM customers WHERE id = :id")
    suspend fun getCustomerById(id: Int): CustomerEntity

    @Query("SELECT * FROM customers WHERE id = :id LIMIT 1")
    suspend fun getCustomerByIdOrNull(id: Int): CustomerEntity?

    @Query("SELECT * FROM customers WHERE stableId = :stableId LIMIT 1")
    suspend fun getCustomerByStableId(stableId: String): CustomerEntity?

    @Query("SELECT * FROM customers WHERE accountBalance != 0 ORDER BY lastPurchaseTime DESC")
    suspend fun getAllCustomers(): List<CustomerEntity>

    @Query("SELECT * FROM customers WHERE phone = :phone")
    suspend fun getCustomerByPhone(phone: String): CustomerEntity

    @Query("SELECT * FROM customers WHERE phone = :phone LIMIT 1")
    suspend fun getCustomerByPhoneOrNull(phone: String): CustomerEntity?

    @Query("SELECT COUNT(*) AS customer_count FROM customers WHERE phone= :phone")
    suspend fun getCustomerCount(phone: String): Int

    @Query("UPDATE customers SET accountBalance = :newBalance WHERE id = :id")
    suspend fun updateCustomerBalance(id: Int, newBalance: Int)

    @Query("UPDATE customers SET lastPurchaseTime = :lastPurchaseTime WHERE id = :id")
    suspend fun updateLastPurchaseTime(id: Int, lastPurchaseTime: Long)

    @Update
    suspend fun updateCustomerInfo(customer: CustomerEntity)

    @Query("UPDATE customers SET name = :name, nameSearchKey = :nameSearchKey WHERE phone = :phone")
    suspend fun updateCustomerNameByPhone(phone: String, name: String, nameSearchKey: String?)

    @Delete
    suspend fun deleteCustomer(customer: CustomerEntity)

    @Query("UPDATE customers SET isSavedInContacts = :isSaved WHERE phone = :phone")
    suspend fun markCustomerAsSavedInContacts(phone: String, isSaved: Boolean = true)

    @Query("SELECT * FROM customers WHERE isBlackListed = 1")
    fun getBlackListedCustomers(): Flow<List<CustomerEntity>>

    @Query("UPDATE customers SET isBlackListed = 1 WHERE phone = :phone")
    suspend fun blackListCustomer(phone: String)

    @Query("UPDATE customers SET isBlackListed = 0 WHERE phone = :phone")
    suspend fun unBlackListCustomer(phone: String)

    @Query(
        """
        SELECT * FROM customers
        WHERE phone LIKE '%' || :searchQuery || '%'
        OR name LIKE '%' || :searchQuery || '%'
    """
    )
    fun searchCustomer(searchQuery: String): Flow<List<CustomerEntity>>

    @Query("SELECT * FROM customers ORDER BY name COLLATE NOCASE ASC")
    fun observeAllCustomersOrdered(): Flow<List<CustomerEntity>>

    @Query(
        """
        SELECT * FROM customers
        WHERE phone LIKE '%' || :rawQuery || '%'
           OR name LIKE '%' || :rawQuery || '%'
           OR (nameSearchKey IS NOT NULL AND nameSearchKey LIKE '%' || :normalizedQuery || '%')
        ORDER BY name COLLATE NOCASE ASC
        """
    )
    fun searchCustomersDirectory(
        rawQuery: String,
        normalizedQuery: String,
    ): Flow<List<CustomerEntity>>

    @Query(
        """
        SELECT * FROM customers
        WHERE phone LIKE :phoneMask
    """
    )
    suspend fun findByPhoneMask(phoneMask: String): List<CustomerEntity>

    suspend fun findBestMatch(
        phoneMask: String,
        firstName: String,
        lastName: String
    ): CustomerEntity? {
        val first = firstName.trim().lowercase()
        val last = lastName.trim().lowercase()
        if (first.isEmpty()) return null
        return findByPhoneMask(phoneMask).firstOrNull { entity ->
            matchesMaskedCustomerName(entity.name, first, last)
        }
    }
}

private fun matchesMaskedCustomerName(
    fullName: String,
    firstLower: String,
    lastLower: String,
): Boolean {
    val name = fullName.trim().lowercase()

    val parts = name.split("\\s+".toRegex())
    if (parts.isEmpty()) return false

    if (parts.first() != firstLower) return false

    if (lastLower.isEmpty()) return true

    return parts.drop(1).any { it == lastLower }
}