package com.onebingwa.app.customers.domain.repository

import com.onebingwa.app.customers.domain.model.Customer
import java.util.UUID

interface CustomerRepository {
    suspend fun getById(id: UUID): Customer?

    suspend fun getByPhone(phone: String): Customer?

    /** Find by normalized phone, or insert a new global customer. */
    suspend fun getOrCreate(phone: String, name: String = phone): Customer

    suspend fun insert(customer: Customer)
}
