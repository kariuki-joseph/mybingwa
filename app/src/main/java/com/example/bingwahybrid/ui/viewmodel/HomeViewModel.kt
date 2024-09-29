package com.example.bingwahybrid.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.data.repository.TransactionRepository
import com.example.bingwahybrid.data.models.Transaction
import com.example.bingwahybrid.data.models.TransactionWithDetails
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HomeViewModel(private val transactionRepository: TransactionRepository): ViewModel() {
    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    val transactions: StateFlow<List<Transaction>> = _transactions

    private val _transactionsWithDetails = MutableStateFlow<List<TransactionWithDetails>>(emptyList())
    val transactionsWithDetails: StateFlow<List<TransactionWithDetails>> = _transactionsWithDetails

    private val _selectedChip = MutableStateFlow("All")
    val selectedChip: StateFlow<String> = _selectedChip

    init {
        loadTransactions()
        loadTransactionsWithDetails()
    }

    private fun loadTransactions() {
        viewModelScope.launch {
            _transactions.value = transactionRepository.getAllTransactions()
        }
    }

    private fun loadTransactionsWithDetails() {
        viewModelScope.launch {
            _transactionsWithDetails.value = transactionRepository.getTransactionsWithDetails()
        }
    }

    fun setInitialTransactions(transactions: List<Transaction>) {
        _transactions.value = transactions
    }

    fun addTransaction(transaction: Transaction) {
        viewModelScope.launch {
            transactionRepository.insertTransaction(transaction)

            val currentTransactions = _transactions.value.toMutableList() // Create a mutable copy of the current list
            currentTransactions.add(transaction) // Add the new transaction
            _transactions.value = currentTransactions // Set the updated list back to the state flow
        }
    }

    fun onChipSelected(chip: String) {
        _selectedChip.value = chip
    }
}