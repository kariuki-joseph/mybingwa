package com.example.bingwahybrid.data.repository

import com.example.bingwahybrid.data.dao.CustomerDao
import com.example.bingwahybrid.data.models.Customer
import com.example.bingwahybrid.data.models.CustomerEntity

class CustomerRepositoryImpl(private val customerDao: CustomerDao) : CustomerRepository {
    override suspend fun insertCustomer(customer: Customer) {
        if (customer is CustomerEntity) {
            customerDao.insert(customer)
        }
    }

    override suspend fun getCustomerById(id: Int): CustomerEntity? {
        return customerDao.getCustomerById(id)
    }
}