package com.example.bingwahybrid.domain.usecase.customer

import android.util.Log
import com.example.bingwahybrid.domain.customers.model.Customer
import com.example.bingwahybrid.domain.customers.repository.CustomerRepository
import com.example.bingwahybrid.domain.utils.normalizeNameSearchKey
import javax.inject.Inject

private const val TAG = "UpdateCustomerInfoUseCase"

class UpdateCustomerInfoUseCase @Inject constructor(
    private val customerRepository: CustomerRepository,
) {
    suspend operator fun invoke(customer: Customer) {
        try {
            val updatedCustomer = customer.copy(
                nameSearchKey = normalizeNameSearchKey(customer.name),
            )
            customerRepository.updateCustomerInfo(updatedCustomer)
        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            e.printStackTrace()
            throw e
        }
    }
}