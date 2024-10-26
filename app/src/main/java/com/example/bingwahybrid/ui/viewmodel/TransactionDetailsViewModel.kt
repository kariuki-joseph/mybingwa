package com.example.bingwahybrid.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.data.models.TransactionDTO
import com.example.bingwahybrid.data.repository.CustomerRepository
import com.example.bingwahybrid.data.repository.OfferRepository
import com.example.bingwahybrid.data.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class TransactionDetailsViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val offerRepository: OfferRepository,
    private val customerRepository: CustomerRepository,
) : ViewModel() {

    private val _transactionDetails = MutableStateFlow<TransactionDTO?>(null)
    val transactionDetails: StateFlow<TransactionDTO?> = _transactionDetails.asStateFlow()

    fun loadTransactionDetails(transactionId: UUID) {
        viewModelScope.launch {
            val transaction = transactionRepository.getTransactionById(transactionId)
            val offer = transaction.offerId?.let { offerRepository.getOfferById(it) }
            val customer = customerRepository.getCustomerById(transaction.customerId)

            _transactionDetails.value = TransactionDTO(
                transaction = transaction,
                customer = customer!!,
                offer = offer
            )
        }
    }
}