package com.example.bingwahybrid.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.data.repository.TransactionRepository
import com.example.bingwahybrid.data.models.TransactionDetails
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private val _transactions = MutableStateFlow<List<TransactionDetails>>(emptyList())
    val transactions: StateFlow<List<TransactionDetails>> = _transactions

    private val _selectedChip = MutableStateFlow("All")
    val selectedChip: StateFlow<String> = _selectedChip

    init {
        loadTransactionsWithDetails()
    }

    fun observeSmsTransactions(smsViewModel: SmsViewModel) {
        smsViewModel.transactions.observeForever { newTransactions ->
            println("New transactions received: $newTransactions")
            _transactions.value += newTransactions
        }
    }

    private fun loadTransactionsWithDetails() {
        viewModelScope.launch {
            println("Getting transactions from Database running...")
            _transactions.value = transactionRepository.getTransactionsWithDetails()
        }
    }

    fun onChipSelected(chip: String) {
        _selectedChip.value = chip
    }
}
