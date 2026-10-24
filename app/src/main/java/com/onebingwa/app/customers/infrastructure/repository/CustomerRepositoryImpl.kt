package com.onebingwa.app.customers.infrastructure.repository

import android.database.sqlite.SQLiteConstraintException
import com.onebingwa.app.customers.domain.model.Customer
import com.onebingwa.app.customers.domain.repository.CustomerRepository
import com.onebingwa.app.customers.infrastructure.dao.CustomerDao
import com.onebingwa.app.customers.infrastructure.mapper.toDomain
import com.onebingwa.app.customers.infrastructure.mapper.toEntity
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CustomerRepositoryImpl @Inject constructor(
    private val customerDao: CustomerDao,
) : CustomerRepository {

    override suspend fun getById(id: UUID): Customer? =
        customerDao.getById(id)?.toDomain()

    override suspend fun getByPhone(phone: String): Customer? {
        val probe = Customer.create(phone = phone)
        return customerDao.getByPhone(probe.phone)?.toDomain()
    }

    override suspend fun getOrCreate(phone: String, name: String): Customer {
        val created = Customer.create(phone = phone, name = name)
        customerDao.getByPhone(created.phone)?.toDomain()?.let { return it }
        return try {
            customerDao.insert(created.toEntity())
            created
        } catch (_: SQLiteConstraintException) {
            customerDao.getByPhone(created.phone)?.toDomain()
                ?: throw IllegalStateException("Customer insert raced but row missing for ${created.phone}")
        }
    }

    override suspend fun insert(customer: Customer) {
        customerDao.insert(customer.toEntity())
    }
}
