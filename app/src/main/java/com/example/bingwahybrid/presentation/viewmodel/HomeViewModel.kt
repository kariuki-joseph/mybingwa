package com.example.bingwahybrid.presentation.viewmodel

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.data.enums.TransactionStatus
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.enums.TransactionType
import com.example.bingwahybrid.domain.model.Agent
import com.example.bingwahybrid.domain.model.AgentCommission
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.repository.AuthRepository
import com.example.bingwahybrid.domain.repository.PrefsRepository
import com.example.bingwahybrid.domain.repository.SubscriptionPackageRepository
import com.example.bingwahybrid.domain.repository.SubscriptionRepository
import com.example.bingwahybrid.domain.services.SmsProcessingService
import com.example.bingwahybrid.domain.usecase.DecrementCustomerBalanceUseCase
import com.example.bingwahybrid.domain.usecase.DialUssdUseCase
import com.example.bingwahybrid.domain.usecase.FormatUssdUseCase
import com.example.bingwahybrid.domain.usecase.GetCommissionForDatesUseCase
import com.example.bingwahybrid.domain.usecase.ObserveTransactionsUseCase
import com.example.bingwahybrid.domain.usecase.UpdateTransactionStatusUseCase
import com.example.bingwahybrid.domain.utils.todayRange
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Calendar
import javax.inject.Inject

private const val TAG = "HomeViewModel"

@HiltViewModel
class HomeViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val observeTransactionsUseCase: ObserveTransactionsUseCase,
    private val authRepository: AuthRepository,
    private val prefsRepository: PrefsRepository,
    private val dialUssdUseCase: DialUssdUseCase,
    private val updateTransactionStatusUseCase: UpdateTransactionStatusUseCase,
    private val decrementCustomerBalanceUseCase: DecrementCustomerBalanceUseCase,
    private val formatUssdUseCase: FormatUssdUseCase,
    private val subscriptionPackageRepository: SubscriptionPackageRepository,
    private val getCommissionForDatesUseCase: GetCommissionForDatesUseCase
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
        .map { list ->
            list.filter {
                it.rescheduleInfo?.parentTransactionId == null && it.type != TransactionType.SUBSCRIPTION_RENEWAL
            }
        }
        .stateIn(
            viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Counts for different statuses
    val successCount: StateFlow<Int> = transactions.map { list ->
        list.count { it.status == TransactionStatus.SUCCESS && it.time in todayRange() }
    }.stateIn(viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = 0)

    val failedCount: StateFlow<Int> = transactions.map { list ->
        list.count { it.status == TransactionStatus.FAILED && it.time in todayRange() }
    }.stateIn(viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = 0)

    val agentCommissions: StateFlow<List<AgentCommission>> =
        getCommissionForDatesUseCase.agentCommissions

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
        getAgentCommissions()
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

    fun toggleAppState() {
        viewModelScope.launch {
            val newState = !prefsRepository.isAppActive.value
            prefsRepository.saveSetting(AppSetting.IS_USSD_PROCESSING, false.toString())
            if (newState) {
                prefsRepository.setAppActive(true)
                startService()
                _snackbarMessage.value = "Requests processing started successfully"
            } else {
                prefsRepository.setAppActive(false)
                stopService()
                _snackbarMessage.value = "Requests processing has been paused"
            }
        }
    }

    private fun getAgentCommissions() {
        viewModelScope.launch(Dispatchers.IO) {
            getCommissionForDatesUseCase(getCurrentWeekDates())
        }
    }

    private fun getCurrentWeekDates(): List<String> {
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        val today = LocalDate.now()
        val startOfWeek = today.with(DayOfWeek.SUNDAY).let {
            if (today.dayOfWeek != DayOfWeek.SUNDAY) it.minusWeeks(1) else it
        }

        return (0..6).map { startOfWeek.plusDays(it.toLong()).format(formatter) }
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

    fun retryTransaction(transaction: Transaction) {
        if (transaction.offer == null) return
        viewModelScope.launch(Dispatchers.IO) {
            val ussdCode =
                formatUssdUseCase(transaction.offer.ussdCode, transaction.customer.phone)
            updateTransactionStatusUseCase(transaction.id, TransactionStatus.SUCCESS)
            decrementCustomerBalanceUseCase(transaction.customer, transaction.offer.price)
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
            val expiryTime = subscriptionPackageRepository.getSubscriptionExpiryTime()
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

    private fun startService() {
        val serviceIntent = Intent(context, SmsProcessingService::class.java)
        ContextCompat.startForegroundService(context, serviceIntent)
    }

    private fun stopService() {
        val serviceIntent = Intent(context, SmsProcessingService::class.java)
        context.stopService(serviceIntent)
    }
}
