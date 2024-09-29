package com.example.bingwahybrid.data.repository

import com.example.bingwahybrid.data.dao.CustomerDao
import com.example.bingwahybrid.data.models.Customer

class CustomerRepository(private val customerDao: CustomerDao) {
    suspend fun getCustomerById(id: Int): Customer? {
        return customerDao.getCustomerById(id)
    }

    suspend fun insertCustomer(customer: Customer) {
        customerDao.insert(customer)
    }
}