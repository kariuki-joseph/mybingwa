package com.onebingwa.app.domain.usecase.customer

import android.util.Log
import com.onebingwa.app.domain.customers.model.Customer
import com.onebingwa.app.domain.customers.repository.CustomerRepository
import com.onebingwa.app.domain.utils.normalizeNameSearchKey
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