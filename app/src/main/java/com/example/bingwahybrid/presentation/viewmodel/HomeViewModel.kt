package com.example.bingwahybrid.presentation.viewmodel

import android.content.Context
import android.util.Log
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.app_lifecycle.interfaces.AppControl
import com.example.bingwahybrid.domain.auth.models.Agent
import com.example.bingwahybrid.domain.auth.repository.AuthRepository
import com.example.bingwahybrid.domain.auth.usecase.LogoutUserUseCase
import com.example.bingwahybrid.domain.enums.AccountHealthStatus
import com.example.bingwahybrid.domain.enums.AppState
import com.example.bingwahybrid.domain.enums.LoadingState
import com.example.bingwahybrid.domain.enums.ProcessingMode
import com.example.bingwahybrid.domain.enums.StartupState
import com.example.bingwahybrid.domain.enums.SubscriptionType
import com.example.bingwahybrid.domain.features.enums.FeatureCodes
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.model.Transaction.Companion.isAutoRenewalParentTransaction
import com.example.bingwahybrid.domain.model.Transaction.Companion.isAutoRenewalTransaction
import com.example.bingwahybrid.domain.model.Transaction.Companion.isBalanceCheck
import com.example.bingwahybrid.domain.model.Transaction.Companion.isProcessing
import com.example.bingwahybrid.domain.model.Transaction.Companion.isScheduled
import com.example.bingwahybrid.domain.model.Transaction.Companion.isSubscriptionRenewal
import com.example.bingwahybrid.domain.settings.repository.AccessibilityRepository
import com.example.bingwahybrid.domain.account.repository.AccountHealthRepository
import com.example.bingwahybrid.domain.updates.repository.AppUpdateRepository
import com.example.bingwahybrid.domain.statistics.repository.BalanceRepository
import com.example.bingwahybrid.domain.settings.repository.SettingsRepository
import com.example.bingwahybrid.domain.statistics.repository.StatisticsRepository
import com.example.bingwahybrid.domain.transactions.repository.TransactionRepository
import com.example.bingwahybrid.domain.security.TokenRefreshService
import com.example.bingwahybrid.domain.security.exceptions.TokenExpiredException
import com.example.bingwahybrid.domain.security.exceptions.TokenNotFoundException
import com.example.bingwahybrid.domain.security.repository.TokenRepository
import com.example.bingwahybrid.domain.socket.SocketService
import com.example.bingwahybrid.domain.statistics.model.AgentCommission
import com.example.bingwahybrid.domain.statistics.usecase.GetCommissionForDatesUseCase
import com.example.bingwahybrid.domain.subscriptions.repository.SubscriptionRepository
import com.example.bingwahybrid.domain.updates.enums.UpdateState
import com.example.bingwahybrid.domain.transactions.usecases.RetryTransactionUseCase
import com.example.bingwahybrid.infrastructure.subscriptions.workers.managers.SubscriptionMigrationWorkManager
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Calendar
import javax.inject.Inject
import kotlin.time.Duration.Companion.minutes

private const val TAG = "HomeViewModel"

@HiltViewModel
class HomeViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val authRepository: AuthRepository,
    private val subscriptionRepository: SubscriptionRepository,
    private val getCommissionForDatesUseCase: GetCommissionForDatesUseCase,
    private val logoutUserUseCase: LogoutUserUseCase,
    private val retryTransactionUseCase: RetryTransactionUseCase,
    private val appControl: AppControl,
    private val appUpdateRepository: AppUpdateRepository,
    private val transactionRepository: TransactionRepository,
    private val balanceRepository: BalanceRepository,
    private val statisticsRepository: StatisticsRepository,
    private val settingsRepository: SettingsRepository,
    private val socketService: SocketService,
    private val accessibilityRepository: AccessibilityRepository,
    private val accountHealthRepository: AccountHealthRepository,
    private val tokenRepository: TokenRepository,
    private val tokenRefreshService: TokenRefreshService
) : ViewModel() {
    val appState: StateFlow<AppState> = appControl.appState

    val processingMode: StateFlow<ProcessingMode> = settingsRepository.processingMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProcessingMode.EXPRESS)

    val isConnected: StateFlow<Boolean> = socketService.isConnected
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val agent: StateFlow<Agent?> = authRepository.agent

    private val _activeSubscriptionType = MutableStateFlow<SubscriptionType?>(null)
    val activeSubscriptionType: StateFlow<SubscriptionType?> = _activeSubscriptionType

    private val _subscriptionLimit = MutableStateFlow(0L)
    val subscriptionLimit: StateFlow<Long> = _subscriptionLimit.asStateFlow()

    private var countdownJob: Job? = null
    private var tokenValidationJob: Job? = null

    val agentFirstName: StateFlow<String?> = agent.map { agent ->
        agent?.firstName
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _greetings = MutableStateFlow("Hello")
    val greetings: StateFlow<String> = _greetings.asStateFlow()

    val liveTransactions: StateFlow<List<Transaction>> = transactionRepository.liveTransactions
        .map { transactionsMap ->
            transactionsMap.values.asSequence()
                .filterNot { it.isAutoRenewalParentTransaction() }
                .filterNot { it.isAutoRenewalTransaction() }
                .filterNot { it.isSubscriptionRenewal() }
                .filterNot { it.isScheduled() }
                .filterNot { it.isProcessing() }
                .filterNot { it.isBalanceCheck() }
                .sortedByDescending { it.createdAt }.toList()
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val successCount: StateFlow<Int> = transactionRepository.getSuccessCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val failedCount: StateFlow<Int> = transactionRepository.getFailedCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val agentCommissions: StateFlow<List<AgentCommission>> =
        getCommissionForDatesUseCase.agentCommissions

    private val _logoutSuccess = MutableStateFlow(false)
    val logoutSuccess: StateFlow<Boolean> = _logoutSuccess

    private val _snackBarMessage = MutableStateFlow<String?>(null)
    val snackBarMessage: StateFlow<String?> = _snackBarMessage

    val balanceLoadingState: StateFlow<LoadingState> = balanceRepository.loadingState
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = LoadingState.Idle
        )

    val airtimeUsedToday: StateFlow<Double> = statisticsRepository.getAirtimeUsedToday()
        .map {
            it ?: 0.0
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val airtimeBalance: StateFlow<String> = balanceRepository.getAirtimeBalance()

    private val _isTransactionsHidden = MutableStateFlow(false)
    val isTransactionsHidden: StateFlow<Boolean> = _isTransactionsHidden.asStateFlow()

    private val _isAirtimeHidden = MutableStateFlow(false)
    val isAirtimeHidden: StateFlow<Boolean> = _isAirtimeHidden.asStateFlow()

    val updateState: StateFlow<UpdateState> = appUpdateRepository.updateState

    val accountHealthStatus: StateFlow<AccountHealthStatus> =
        accountHealthRepository.accountHealthStatus
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                AccountHealthStatus.HEALTHY
            )

    private val _startupState = MutableStateFlow<StartupState>(StartupState.Idle)
    val startupState: StateFlow<StartupState> = _startupState.asStateFlow()

    private var previousAppState: AppState = AppState.STATE_STOPPED
    private var previousStartupState: StartupState = StartupState.Idle
    private var userInitiatedTransition = false

    init {
        checkForUpdates()
        loadAgent()
        createGreetings()
        startGreetingTimer()
        getAgentCommissions()
        observeActivePlans()
        syncAccessibilityStatus()
        observeStateTransitions()
    }

    private fun checkForUpdates() {
        viewModelScope.launch {
            appUpdateRepository.checkForUpdates()
        }
    }

    private fun observeActivePlans() {
        viewModelScope.launch {
            subscriptionRepository.activePlansFlow.collect { subscriptions ->

                val now = System.currentTimeMillis()

                val unlimited = subscriptions.firstOrNull {
                    it.featureCode == FeatureCodes.SUBSCRIPTION_BINGWAHYBRID &&
                            it.type == SubscriptionType.UNLIMITED &&
                            it.limit > now
                }

                val limited = subscriptions.firstOrNull {
                    it.featureCode == FeatureCodes.SUBSCRIPTION_BINGWAHYBRID &&
                            it.type == SubscriptionType.LIMITED &&
                            it.limit > 0
                }

                when {
                    unlimited != null -> {
                        _activeSubscriptionType.value = SubscriptionType.UNLIMITED
                        startCountdownTimer(unlimited.limit)
                    }

                    limited != null -> {
                        stopCountdownTimer()
                        _activeSubscriptionType.value = SubscriptionType.LIMITED
                        _subscriptionLimit.value = limited.limit
                    }

                    else -> {
                        stopCountdownTimer()
                        _activeSubscriptionType.value = null
                        _subscriptionLimit.value = 0L
                    }
                }
            }
        }
    }

    private fun startCountdownTimer(expiryTimeMillis: Long) {
        stopCountdownTimer()

        countdownJob = viewModelScope.launch {
            val serverTime =
                accountHealthRepository.getLastKnownServerTime()
                    ?: System.currentTimeMillis()

            while (isActive) {
                val now = maxOf(System.currentTimeMillis(), serverTime)
                val remainingTime = expiryTimeMillis - now

                if (remainingTime <= 0) {
                    _subscriptionLimit.value = 0L
                    stopCountdownTimer()
                    break
                }

                _subscriptionLimit.value = remainingTime
                delay(1000L)
            }
        }
    }

    private fun stopCountdownTimer() {
        countdownJob?.cancel()
        countdownJob = null
    }

    private fun loadAgent() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                authRepository.getLoggedInAgent()
            } catch (e: Exception) {
                _snackBarMessage.value = e.message.toString()
            }

        }
    }

    fun startTokenValidation() {
        viewModelScope.launch {
            validateAndRefreshAccessToken()
        }
    }

    fun toggleAppState() {
        userInitiatedTransition = true
        viewModelScope.launch {
            try {
                when (appState.value) {
                    AppState.STATE_RUNNING -> {
                        appControl.pauseApp()
                        _snackBarMessage.value = "Processing paused"
                    }

                    AppState.STATE_PAUSED -> {
                        _startupState.value = StartupState.Loading
                        if (!validateAndRefreshAccessToken()) {
                            userInitiatedTransition = false
                            return@launch
                        }
                        appControl.resumeApp()
                        _startupState.value = StartupState.Success
                        _snackBarMessage.value = "Processing resumed"
                    }

                    AppState.STATE_STOPPED -> {
                        _startupState.value = StartupState.Loading
                        if (!validateAndRefreshAccessToken()) {
                            userInitiatedTransition = false
                            return@launch
                        }
                        appControl.startApp()
                        _startupState.value = StartupState.Success
                        _snackBarMessage.value = "Processing started successfully"
                    }
                }
            } catch (e: Exception) {
                _snackBarMessage.value = e.message
                _startupState.value = StartupState.Error(e.message.toString())
                userInitiatedTransition = false
            }
        }
    }

    private fun observeStateTransitions() {
        viewModelScope.launch {
            combine(appState, startupState) { currentAppState, currentStartupState ->
                Pair(currentAppState, currentStartupState)
            }.collect { (currentAppState, currentStartupState) ->
                if (userInitiatedTransition &&
                    currentAppState != previousAppState &&
                    currentAppState == AppState.STATE_RUNNING
                ) {
                    vibrateDevice(250L)
                }

                if (userInitiatedTransition && currentAppState != previousAppState) {
                    userInitiatedTransition = false
                }

                previousAppState = currentAppState
                previousStartupState = currentStartupState
            }
        }
    }

    private fun vibrateDevice(durationMs: Long) {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager =
                    context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vibratorManager.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }

            vibrator.vibrate(
                VibrationEffect.createOneShot(
                    durationMs,
                    VibrationEffect.DEFAULT_AMPLITUDE
                )
            )
        } catch (e: Exception) {
        }
    }

    fun stopApp() {
        viewModelScope.launch {
            try {
                appControl.stopApp()
                _snackBarMessage.value = "Processing stopped successfully"
            } catch (e: Exception) {
                _snackBarMessage.value = e.message
            }
        }
    }

    private fun syncAccessibilityStatus() {
        viewModelScope.launch {
            when (settingsRepository.processingMode.value) {
                ProcessingMode.ADVANCED -> {
                    accessibilityRepository.requestAccessibilityStatus()
                }

                ProcessingMode.HYBRID -> {
                    accessibilityRepository.requestAccessibilityStatus()
                }

                ProcessingMode.EXPRESS -> {}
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
            else -> "Good Evening"
        }
        _greetings.value = greeting
    }

    private fun startGreetingTimer() {
        viewModelScope.launch {
            while (true) {
                delay(1.minutes)
                createGreetings()
            }
        }
    }

    fun retryTransaction(transaction: Transaction) {
        if (transaction.offer == null) return
        viewModelScope.launch(Dispatchers.IO) {
            try {
                retryTransactionUseCase(transaction)
            } catch (e: Exception) {
                _snackBarMessage.value = e.message.toString()
            }
        }
    }

    fun logoutUser() {
        viewModelScope.launch {
            try {
                logoutUserUseCase()
                _logoutSuccess.value = true
            } catch (e: Exception) {
                _logoutSuccess.value = false
                _snackBarMessage.value = e.message.toString()
            }
        }
    }

    fun resetSnackBarMessage() {
        _snackBarMessage.value = null
    }

    fun updateApp() {
        when (updateState.value) {
            is UpdateState.UpdateRequired -> {
                val updateRequired = updateState.value as UpdateState.UpdateRequired
                val apkUrl = updateRequired.apkUrl

                if (apkUrl.isBlank()) {
                    val versionText = if (updateRequired.versionCode == "Latest") {
                        "a new version"
                    } else {
                        "version ${updateRequired.versionCode}"
                    }
                    _snackBarMessage.value =
                        "Please connect to the internet to download the update. $versionText is available."
                    return
                }

                appUpdateRepository.downloadAndInstall(apkUrl)
            }

            else -> {}
        }
    }

    fun onLongPressStart() {
        viewModelScope.launch {
            if (appState.value == AppState.STATE_PAUSED || appState.value == AppState.STATE_STOPPED) {
                startTokenValidation()
                SubscriptionMigrationWorkManager.scheduleSubscriptionMigrationWorker(context)
            }
        }
    }

    private suspend fun validateAndRefreshAccessToken(): Boolean {
        if (tokenValidationJob == null || !tokenValidationJob!!.isActive) {
            tokenValidationJob?.cancel()
            if (_startupState.value is StartupState.Error) {
                _startupState.value = StartupState.Idle
            }

            tokenValidationJob = viewModelScope.launch(Dispatchers.IO) {
                try {
                    tokenRepository.validateAccessToken()
                } catch (e: TokenExpiredException) {
                    val refreshToken = tokenRepository.getRefreshToken()

                    if (refreshToken == null || refreshToken.isBlank()) {
                        _snackBarMessage.value = e.message
                        _startupState.value = StartupState.Error(e.message ?: "Token expired")
                        return@launch
                    }

                    try {
                        val success = tokenRefreshService.refreshAccessToken()
                        if (!success) {
                            _snackBarMessage.value = e.message
                            _startupState.value = StartupState.Error(e.message ?: "Token expired")
                            return@launch
                        }
                    } catch (refreshError: Exception) {
                        _snackBarMessage.value = refreshError.message
                        _startupState.value =
                            StartupState.Error(refreshError.message ?: "Token refresh failed")
                        return@launch
                    }
                } catch (e: TokenNotFoundException) {
                    _snackBarMessage.value = e.message
                    _startupState.value = StartupState.Error(e.message ?: "Token not found")
                } catch (e: Exception) {
                    _snackBarMessage.value = e.message
                    _startupState.value = StartupState.Error(e.message ?: "Token validation failed")
                }
            }
        }

        tokenValidationJob?.join()
        return _startupState.value !is StartupState.Error
    }


    fun hideShowUpdateDialog() {
        val tenMin = 1000 * 60 * 60 * 10L
        appUpdateRepository.hideInstallDialog(tenMin)
    }

    fun onToggleTransactionsVisibility() {
        _isTransactionsHidden.value = !_isTransactionsHidden.value
    }

    fun onToggleAirtimeVisibility() {
        _isAirtimeHidden.value = !_isAirtimeHidden.value
    }

    fun refreshBalance() {
        viewModelScope.launch {
            try {
                val balance = balanceRepository.refreshAirtimeBalance()
                Log.d(TAG, "Balance refresh succeeded: $balance")
            } catch (e: Exception) {
                Log.e(TAG, "Balance refresh failed", e)
                _snackBarMessage.value = e.message ?: "Failed to refresh balance"
            }
        }
    }

}
