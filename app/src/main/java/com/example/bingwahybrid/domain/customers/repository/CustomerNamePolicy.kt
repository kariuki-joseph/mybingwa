package com.example.bingwahybrid.domain.customers.repository

interface CustomerNamePolicy {
    fun validate(customerName: String)
}