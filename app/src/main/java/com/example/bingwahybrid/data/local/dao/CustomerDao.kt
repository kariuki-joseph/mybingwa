package com.example.bingwahybrid.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.bingwahybrid.data.local.entity.CustomerEntity

@Dao
interface CustomerDao {
    @Insert
    suspend fun insert(customer: CustomerEntity)

    @Query("SELECT * FROM customers WHERE id = :id")
    suspend fun getCustomerById(id: Int): CustomerEntity

    @Query("SELECT * FROM customers")
    suspend fun getAllCustomers(): List<CustomerEntity>

    @Query("SELECT * FROM customers WHERE phone = :phone")
    suspend fun getCustomerByPhone(phone: String): CustomerEntity

    @Query("SELECT COUNT(*) AS customer_count FROM customers WHERE phone= :phone")
    suspend fun getCustomerCount(phone: String): Int

    @Query("UPDATE customers SET accountBalance = :newBalance WHERE id = :id")
    suspend fun updateCustomerBalance(id: Int, newBalance: Int)

    @Query("UPDATE customers SET lastPurchaseTime = :lastPurchaseTime WHERE id = :id")
    suspend fun updateLastPurchaseTime(id: Int, lastPurchaseTime: Long)
}
