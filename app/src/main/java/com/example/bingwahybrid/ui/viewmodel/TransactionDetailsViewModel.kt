package com.example.bingwahybrid.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.data.models.CustomerEntity
import com.example.bingwahybrid.data.models.Offer
import com.example.bingwahybrid.data.models.Transaction
import com.example.bingwahybrid.data.models.TransactionDetails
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
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private val _transactionDetails = MutableStateFlow<TransactionDetails?>(null)
    val transactionDetails: StateFlow<TransactionDetails?> = _transactionDetails.asStateFlow()

    private val _customer = MutableStateFlow<CustomerEntity?>(null)
    val customer: StateFlow<CustomerEntity?> = _customer.asStateFlow()

    private val _transaction = MutableStateFlow<Transaction?>(null)
    val transaction: StateFlow<Transaction?> = _transaction.asStateFlow()

    private val _offer = MutableStateFlow<Offer?>(null)
    val offer: StateFlow<Offer?> = _offer.asStateFlow()

    fun loadTransactionDetails(transactionId: UUID) {
        viewModelScope.launch {
            _transactionDetails.value = transactionRepository.getTransactionWithDetailsById(transactionId)
            _customer.value = transactionRepository.getCustomerByTransactionId(transactionId)
            _transaction.value = transactionRepository.getTransactionById(transactionId)
            _offer.value = transactionRepository.getOfferByTransactionId(transactionId)
        }
    }
}