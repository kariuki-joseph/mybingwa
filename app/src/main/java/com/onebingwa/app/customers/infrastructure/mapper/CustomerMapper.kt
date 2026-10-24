package com.onebingwa.app.customers.infrastructure.mapper

import com.onebingwa.app.customers.domain.model.Customer
import com.onebingwa.app.customers.infrastructure.entity.CustomerEntity

fun CustomerEntity.toDomain(): Customer = Customer.reconstitute(
    id = id,
    name = name,
    phone = phone,
)

fun Customer.toEntity(): CustomerEntity = CustomerEntity(
    id = id,
    name = name,
    phone = phone,
)
