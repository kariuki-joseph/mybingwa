package com.example.bingwahybrid.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.data.models.TransactionDTO
import com.example.bingwahybrid.data.repository.CustomerRepository
import com.example.bingwahybrid.data.repository.OfferRepository
import com.example.bingwahybrid.data.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val offerRepository: OfferRepository,
    private val customerRepository: CustomerRepository,
) : ViewModel() {

    private val _transactions = MutableStateFlow<List<TransactionDTO>>(emptyList())
    val transactions: StateFlow<List<TransactionDTO>> = _transactions.asStateFlow()

    private val _selectedChip = MutableStateFlow("All")
    val selectedChip: StateFlow<String> = _selectedChip

    init {
        loadTransactions()
    }

    private fun loadTransactions() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                transactionRepository.getTransactions()

                transactionRepository.transactions.collect { transactions ->
                    val detailsList = transactions.map { transaction ->
                        val offer = transaction.offerId?.let { offerRepository.getOfferById(it) }
                        val customer = customerRepository.getCustomerById(transaction.customerId)
                        TransactionDTO(transaction, customer!!, offer)
                    }
                    _transactions.value = detailsList
                }
            }
        }
    }

    fun onChipSelected(chip: String) {
        _selectedChip.value = chip
    }
}