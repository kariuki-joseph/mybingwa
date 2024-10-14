package com.example.bingwahybrid.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.data.repository.TransactionRepository
import com.example.bingwahybrid.data.models.TransactionDetails
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    val transactions: StateFlow<List<TransactionDetails>> = transactionRepository.transactions

    private val _selectedChip = MutableStateFlow("All")
    val selectedChip: StateFlow<String> = _selectedChip

    init {
        loadTransactionsWithDetails()
    }

    private fun loadTransactionsWithDetails() {
        viewModelScope.launch {
          transactionRepository.getTransactionsWithDetails()
        }
    }


    fun onChipSelected(chip: String) {
        _selectedChip.value = chip
    }
}
