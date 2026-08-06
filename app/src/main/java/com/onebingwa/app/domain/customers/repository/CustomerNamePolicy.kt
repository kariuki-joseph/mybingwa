package com.onebingwa.app.domain.customers.repository

interface CustomerNamePolicy {
    fun validate(customerName: String)
}