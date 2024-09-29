package com.example.bingwahybrid.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.bingwahybrid.data.models.Customer

@Dao
interface CustomerDao {
    @Insert
    suspend fun insert(customer: Customer)

    @Query("SELECT * FROM customers WHERE id = :id")
    suspend fun getCustomerById(id: Int): Customer?
}