package com.example.bingwahybrid.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.data.models.Offer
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
    private val offerRepository: OfferRepository
    ): ViewModel() {
    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    val transactions: StateFlow<List<Transaction>> = _transactions

    private val _transactionsWithDetails = MutableStateFlow<List<TransactionWithDetails>>(emptyList())
    val transactionsWithDetails: StateFlow<List<TransactionWithDetails>> = _transactionsWithDetails

    private val _selectedChip = MutableStateFlow("All")
    val selectedChip: StateFlow<String> = _selectedChip

    init {
        createInitialOffers()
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

    // create initial offers if db has no offers
    private fun createInitialOffers() {
        viewModelScope.launch {
            val offers = offerRepository.getAllOffers()
            if (offers.isEmpty()) {
                val defaultOffers = listOf(
                    Offer(id = 0, name = "Offer 1", ussdCode = "*123#", price = 1, validity = "1 day"),
                    Offer(id = 0, name = "Offer 9", ussdCode = "*124#", price = 9, validity = "7 days"),
                    Offer(id = 0, name = "Offer 10", ussdCode = "*125#", price = 10, validity = "30 days")
                )

                for (offer in defaultOffers) {
                    offerRepository.insertOffer(offer)
                }
            }
        }
    }
}