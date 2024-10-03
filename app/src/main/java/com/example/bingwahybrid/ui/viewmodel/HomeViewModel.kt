package com.example.bingwahybrid.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.data.repository.TransactionRepository
import com.example.bingwahybrid.data.models.Transaction
import com.example.bingwahybrid.data.models.TransactionWithDetails
import com.example.bingwahybrid.data.repository.OfferRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor (
    private val transactionRepository: TransactionRepository,
    private val offerRepository: OfferRepository,
    private val smsViewModel: SmsViewModel
    ): ViewModel() {
    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    val transactions: StateFlow<List<Transaction>> = _transactions

    private val _transactionsWithDetails = MutableStateFlow<List<TransactionWithDetails>>(emptyList())
    val transactionsWithDetails: StateFlow<List<TransactionWithDetails>> = _transactionsWithDetails

    private val _selectedChip = MutableStateFlow("All")
    val selectedChip: StateFlow<String> = _selectedChip

    init {
        loadTransactionsWithDetails()
        observeSmsMessages()
    }

    fun loadTransactionsWithDetails() {
        viewModelScope.launch {
            println("loadTransactions from viewmodel running...")
            _transactionsWithDetails.value = transactionRepository.getTransactionsWithDetails()
        }
    }

    fun addTransaction(transaction: Transaction) {
        viewModelScope.launch {
            transactionRepository.insertTransaction(transaction)
            loadTransactionsWithDetails()
        }
    }

    fun onChipSelected(chip: String) {
        _selectedChip.value = chip
    }

    private fun observeSmsMessages() {
        smsViewModel.smsMessage.observeForever {
            println("sms message received: $it")
        }
    }
}