package com.example.bingwahybrid.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.model.Agent
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.presentation.dto.TransactionDTO
import com.example.bingwahybrid.domain.repository.AuthRepository
import com.example.bingwahybrid.domain.repository.TransactionRepository
import com.example.bingwahybrid.domain.usecase.ObserveTransactionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val observeTransactionsUseCase: ObserveTransactionsUseCase,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val agent: StateFlow<Agent?> = authRepository.agent

    private val _agentFirstName = MutableStateFlow<String?>(null)
    val agentFirstName: StateFlow<String?> = _agentFirstName.asStateFlow()

    private val _greetings = MutableStateFlow("Hello")
    val greetings: StateFlow<String> = _greetings.asStateFlow()

    val transactions: StateFlow<List<Transaction>> = observeTransactionsUseCase.transactions

    private val _selectedChip = MutableStateFlow("All")
    val selectedChip: StateFlow<String> = _selectedChip

    init {
        loadTransactions()
        loadAgent()
        observeAgentFullName()
        createGreetings()
    }

    private fun loadTransactions() {
        viewModelScope.launch(Dispatchers.IO) {
            observeTransactionsUseCase()
        }
    }

    private fun loadAgent() {
        viewModelScope.launch(Dispatchers.IO) {
            authRepository.fetchAgent()
        }
    }

    fun onChipSelected(chip: String) {
        _selectedChip.value = chip
    }

    private fun createGreetings() {
        val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val greeting = when (currentHour) {
            in 0..11 -> "Good Morning"
            in 12..14 -> "Good Afternoon"
            in 15..22 -> "Good Evening"
            else -> "Good Night"
        }
        _greetings.value = greeting
    }

    private fun observeAgentFullName() {
        agent.onEach { agent ->
            _agentFirstName.value = agent?.firstName
        }.launchIn(viewModelScope)
    }
}