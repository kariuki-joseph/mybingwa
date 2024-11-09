package com.example.bingwahybrid.data.repository

import com.example.bingwahybrid.data.local.dao.CustomerDao
import com.example.bingwahybrid.domain.model.Customer
import com.example.bingwahybrid.data.mappers.toDomain
import com.example.bingwahybrid.data.mappers.toEntity
import com.example.bingwahybrid.domain.repository.CustomerRepository

class CustomerRepositoryImpl(private val customerDao: CustomerDao) : CustomerRepository {
    override suspend fun insertCustomer(customer: Customer) {
        customerDao.insert(customer.toEntity())
    }

    override suspend fun getCustomerById(id: Int): Customer? {
        return customerDao.getCustomerById(id)?.toDomain()
    }
}