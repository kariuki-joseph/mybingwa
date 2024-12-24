package com.example.bingwahybrid.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.data.enums.TransactionStatus
import com.example.bingwahybrid.domain.enums.TransactionType
import com.example.bingwahybrid.domain.model.Agent
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.repository.AuthRepository
import com.example.bingwahybrid.domain.repository.PrefsRepository
import com.example.bingwahybrid.domain.repository.SubscriptionRepository
import com.example.bingwahybrid.domain.usecase.DialUssdUseCase
import com.example.bingwahybrid.domain.usecase.FormatUssdUseCase
import com.example.bingwahybrid.domain.usecase.ObserveTransactionsUseCase
import com.example.bingwahybrid.domain.usecase.UpdateTransactionStatusUseCase
import com.example.bingwahybrid.presentation.dto.FilterChipState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

private const val TAG = "HomeViewModel"

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val observeTransactionsUseCase: ObserveTransactionsUseCase,
    private val authRepository: AuthRepository,
    private val prefsRepository: PrefsRepository,
    private val dialUssdUseCase: DialUssdUseCase,
    private val updateTransactionStatusUseCase: UpdateTransactionStatusUseCase,
    private val formatUssdUseCase: FormatUssdUseCase,
    private val subscriptionRepository: SubscriptionRepository,
) : ViewModel() {

    val isAppActive: StateFlow<Boolean> = prefsRepository.isAppActive

    private val agent: StateFlow<Agent?> = authRepository.agent

    private val _countdownTimer = MutableStateFlow<Long>(0L)
    val countdownTimer: StateFlow<Long> = _countdownTimer.asStateFlow()

    private val _agentFirstName = MutableStateFlow<String?>(null)
    val agentFirstName: StateFlow<String?> = _agentFirstName.asStateFlow()

    private val _greetings = MutableStateFlow("Hello")
    val greetings: StateFlow<String> = _greetings.asStateFlow()

    val transactions: StateFlow<List<Transaction>> = observeTransactionsUseCase.transactions

    // Filtered transactions StateFlow
    private val _filteredTransactions = MutableStateFlow<List<Transaction>>(emptyList())
    val filteredTransactions: StateFlow<List<Transaction>> = _filteredTransactions.asStateFlow()

    private val _selectedChip = MutableStateFlow<FilterChipState>(FilterChipState.All)
    val selectedChip: StateFlow<FilterChipState> = _selectedChip

    // Counts for different statuses
    val totalCount: StateFlow<Int> = transactions.map { list ->
        list.count()
    }.stateIn(viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = 0)

    val failedCount: StateFlow<Int> = transactions.map { list ->
        list.count { it.status == TransactionStatus.FAILED }
    }.stateIn(viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = 0)

    val successCount: StateFlow<Int> = transactions.map { list ->
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfDay = calendar.timeInMillis

        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        val endOfDay = calendar.timeInMillis

        list.count { it.status == TransactionStatus.SUCCESS && it.time in startOfDay..endOfDay }
    }.stateIn(viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = 0)

    val unmatchedCount: StateFlow<Int> = transactions.map { list ->
        list.count { it.status == TransactionStatus.UNMATCHED }
    }.stateIn(viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = 0)

    val scheduledCount: StateFlow<Int> = transactions.map { list ->
        list.count { it.parentTransactionId == null &&  it.status == TransactionStatus.SCHEDULED }
    }.stateIn(viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = 0)

    val siteLinkCount: StateFlow<Int> = transactions.map { list ->
        list.count { it.type == TransactionType.SITE_LINK }
    }.stateIn(viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = 0)

    // logout
    private val _logoutSuccess = MutableStateFlow(false)
    val logoutSuccess: StateFlow<Boolean> = _logoutSuccess

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage

    init {
        startCountdownTimer()
        loadTransactions()
        loadAgent()
        observeAgentFullName()
        createGreetings()
        observeFilteredTransactions()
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

    fun onChipSelected(chip: FilterChipState) {
        _selectedChip.value = chip
    }

    fun toggleAppState() {
        viewModelScope.launch {
            val newState = !prefsRepository.isAppActive.value
            prefsRepository.setAppActive(newState)
            if (newState) {
                _snackbarMessage.value = "Requests processing started successfully"
            } else {
                _snackbarMessage.value = "Requests processing has been paused"
            }
        }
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

    private fun observeFilteredTransactions() {
        // Combine selectedChip and transactions to produce filtered transactions
        combine(selectedChip, observeTransactionsUseCase.transactions) { chip, transactions ->
            val parentTransactions = transactions.filter { it.parentTransactionId == null }
            filterTransactions(chip, parentTransactions)
        }.onEach { filtered ->
            _filteredTransactions.value = filtered
        }.launchIn(viewModelScope)
    }

    private fun filterTransactions(
        chip: FilterChipState,
        transactions: List<Transaction>,
    ): List<Transaction> {
        // Exclude transactions with status PROCESSING
        val filteredTransactions = transactions.filter { it.status != TransactionStatus.PROCESSING }

        return when (chip) {
            is FilterChipState.All -> filteredTransactions
            is FilterChipState.Failed -> filteredTransactions.filter { it.status == TransactionStatus.FAILED }
            is FilterChipState.Successful -> filteredTransactions.filter { it.status == TransactionStatus.SUCCESS }
            is FilterChipState.Unmatched -> filteredTransactions.filter { it.status == TransactionStatus.UNMATCHED }
            is FilterChipState.Scheduled -> filteredTransactions.filter { it.status == TransactionStatus.SCHEDULED }
            is FilterChipState.SiteLink -> filteredTransactions.filter { it.type == TransactionType.SITE_LINK }
        }
    }

    fun retryTransaction(transaction: Transaction) {
        viewModelScope.launch(Dispatchers.IO) {
            if (transaction.offer == null) return@launch

            val ussdCode =
                formatUssdUseCase(transaction.offer.ussdCode, transaction.customer.phone)
            updateTransactionStatusUseCase(transaction.id, TransactionStatus.SCHEDULED)
            dialUssdUseCase(ussdCode, transaction.id.toString())
        }
    }

    fun logoutUser() {
        viewModelScope.launch {
            try {
                authRepository.logoutUser()
                _logoutSuccess.value = true
            } catch (e: Exception) {
                _logoutSuccess.value = false
            }
        }
    }

    private fun startCountdownTimer() {
        viewModelScope.launch {
            val expiryTime = subscriptionRepository.getSubscriptionExpiryTime()
            while (true) {
                val remainingTime = expiryTime - System.currentTimeMillis()
                if (remainingTime <= 0) {
                    _countdownTimer.value = 0L // Timer expired
                    break
                } else {
                    _countdownTimer.value = remainingTime
                }
                delay(1000L) // Update every second
            }
        }
    }

    fun resetSnackbarMessage() {
        _snackbarMessage.value = null
    }
}