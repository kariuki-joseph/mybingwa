package com.example.bingwahybrid.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.presentation.dto.TransactionDTO
import com.example.bingwahybrid.domain.repository.CustomerRepository
import com.example.bingwahybrid.domain.repository.OfferRepository
import com.example.bingwahybrid.domain.repository.TransactionRepository
import com.example.bingwahybrid.domain.services.UssdInterface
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
    private val ussdInterface: UssdInterface
) : ViewModel() {

    private val _transactionDetails = MutableStateFlow<TransactionDTO?>(null)
    val transactionDetails: StateFlow<TransactionDTO?> = _transactionDetails.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _onDeleteSuccess = MutableStateFlow(false)
    val onDeleteSuccess: StateFlow<Boolean> = _onDeleteSuccess.asStateFlow()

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

    fun retryOffer() {
        viewModelScope.launch {
            _transactionDetails.value?.let {
                if(_transactionDetails.value!!.offer == null) {
                    _snackbarMessage.value = "Offer not available"
                    return@launch
                }

                ussdInterface.dialUssd(
                    it.offer!!.ussdCode,
                    it.customer.phone,
                    it.transaction.id
                )
            }
        }
    }

    fun deleteTransaction() {
        viewModelScope.launch{
            _transactionDetails.value?.let {
                transactionRepository.deleteTransaction(it.transaction.id)
                _onDeleteSuccess.value = true
            }
        }
    }

    fun resetSnackbarMessage() {
        _snackbarMessage.value = null
    }
}