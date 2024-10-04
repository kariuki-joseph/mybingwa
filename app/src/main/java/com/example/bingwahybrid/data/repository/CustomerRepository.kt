package com.example.bingwahybrid.data.repository

import com.example.bingwahybrid.data.dao.CustomerDao
import com.example.bingwahybrid.data.models.CustomerEntity

class CustomerRepository(private val customerDao: CustomerDao) {
    suspend fun getCustomerById(id: Int): CustomerEntity? {
        return customerDao.getCustomerById(id)
    }

    suspend fun insertCustomer(customer: CustomerEntity) {
        customerDao.insert(customer)
    }
}