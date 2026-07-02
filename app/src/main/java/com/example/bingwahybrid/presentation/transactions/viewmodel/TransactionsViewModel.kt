package com.example.bingwahybrid.presentation.transactions.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.filter
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.enums.TransactionType
import com.example.bingwahybrid.domain.enums.isFailed
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.model.Transaction.Companion.isAutoRenewalParentTransaction
import com.example.bingwahybrid.domain.model.Transaction.Companion.isAutoRenewalTransaction
import com.example.bingwahybrid.domain.model.Transaction.Companion.isBalanceCheck
import com.example.bingwahybrid.domain.model.Transaction.Companion.isSubscriptionRenewal
import com.example.bingwahybrid.domain.transactions.repository.OngoingTransactionsRepository
import com.example.bingwahybrid.domain.transactions.repository.TransactionRepository
import com.example.bingwahybrid.domain.transactions.usecases.DeleteTransactionUseCase
import com.example.bingwahybrid.domain.transactions.usecases.RetryTransactionUseCase
import com.example.bingwahybrid.domain.utils.last30DaysRange
import com.example.bingwahybrid.domain.utils.last7DaysRange
import com.example.bingwahybrid.domain.utils.todayRange
import com.example.bingwahybrid.domain.utils.yesterdayRange
import com.example.bingwahybrid.presentation.offers.dto.DurationFilter
import com.example.bingwahybrid.presentation.offers.dto.FilterChipState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

private const val TAG = "TransactionsViewModel"

@HiltViewModel
class TransactionsViewModel @Inject constructor(
    private val retryTransactionUseCase: RetryTransactionUseCase,
    private val transactionRepository: TransactionRepository,
    private val ongoingTransactionsRepository: OngoingTransactionsRepository,
    private val deleteTransactionUseCase: DeleteTransactionUseCase,
) : ViewModel() {

    private val _selectedChip = MutableStateFlow<FilterChipState>(FilterChipState.Live)
    val selectedChip: StateFlow<FilterChipState> = _selectedChip

    private val _selectedDurationFilterChip = MutableStateFlow<DurationFilter?>(null)
    val selectedDurationFilterChip: StateFlow<DurationFilter?> = _selectedDurationFilterChip

    private val _liveTransactions = transactionRepository.liveTransactions
        .map { it.values.toSet().toList() }
        .stateIn(
            viewModelScope,
            SharingStarted.Lazily,
            emptyList()
        )

    val liveTransactions: StateFlow<List<Transaction>> = combine(
        _liveTransactions, selectedChip
    ) { liveTransactionList, selectedChip ->
        if (selectedChip !is FilterChipState.Live) return@combine emptyList()

        liveTransactionList
            .asSequence()
            .filterNot { it.isAutoRenewalParentTransaction() }
            .filterNot { it.isAutoRenewalTransaction() }
            .filterNot { it.isSubscriptionRenewal() }
            .filterNot { it.isBalanceCheck() }
            .sortedByDescending { it.createdAt }
            .toList()
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val pagedTransactions: Flow<PagingData<Transaction>> =
        combine(_selectedChip, _selectedDurationFilterChip) { chip, duration ->
            val (startDate, endDate) = getDurationRange(duration)
            val statusList = when (chip) {
                is FilterChipState.Failed -> TransactionStatus.entries.filter { it.isFailed() }
                is FilterChipState.Successful -> listOf(TransactionStatus.SUCCESS)
                is FilterChipState.AwaitingCommission -> listOf(TransactionStatus.PENDING_AWAITING_COMMISSION)
                is FilterChipState.Unmatched -> listOf(TransactionStatus.UNMATCHED)
                is FilterChipState.Scheduled -> listOf(TransactionStatus.RESCHEDULED)
                is FilterChipState.Pending -> listOf(TransactionStatus.SCHEDULED)
                is FilterChipState.EngageBot -> listOf(TransactionStatus.ENGAGE_BOT_ACTIVE)
                else -> emptyList()
            }

            val type = when (chip) {
                is FilterChipState.SiteLink -> TransactionType.SITE_LINK
                else -> null
            }

            if (chip is FilterChipState.Pending) {
                transactionRepository.getPagedTransactions(statusList, type, startDate, endDate)
                    .map { pagingData ->
                        pagingData.filter { transaction ->
                            !ongoingTransactionsRepository.contains(transaction.id)
                        }
                    }
            } else {
                transactionRepository.getPagedTransactions(statusList, type, startDate, endDate)
            }
        }.flatMapLatest { it }.cachedIn(viewModelScope)


    private val _searchedTransactions = MutableStateFlow<List<Transaction>>(emptyList())
    val searchedTransactions: StateFlow<List<Transaction>> = _searchedTransactions.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching = _isSearching.asStateFlow()

    private val _selectionMode = MutableStateFlow(false)
    val selectionMode: StateFlow<Boolean> = _selectionMode.asStateFlow()

    private val _selectedTransactions = MutableStateFlow<Set<Transaction>>(emptySet())
    val selectedTransactions: StateFlow<Set<Transaction>> = _selectedTransactions.asStateFlow()

    private val _searchText = MutableStateFlow("")
    val searchText = _searchText.asStateFlow()

    private val _showSearch = MutableStateFlow(false)
    val showSearch: StateFlow<Boolean> = _showSearch.asStateFlow()

    init {
        listenForLiveSearch()
    }

    fun updateSearchQuery(query: String) {
        _searchText.value = query
    }

    fun setSelectedChip(chip: FilterChipState) {
        _selectedChip.value = chip
        when (chip) {
            is FilterChipState.Live, is FilterChipState.Scheduled -> _selectedDurationFilterChip.value =
                null

            else -> if (_selectedDurationFilterChip.value == null) _selectedDurationFilterChip.value =
                DurationFilter.Today
        }
    }

    fun startSearch() {
        _showSearch.value = true
    }

    fun startSelectionMode() {
        _selectionMode.value = true
    }

    fun stopSelectionMode() {
        _selectionMode.value = false
        _selectedTransactions.value = emptySet()
    }

    fun toggleSelectedTransaction(transaction: Transaction) {
        _selectedTransactions.value = if (_selectedTransactions.value.contains(transaction)) {
            _selectedTransactions.value - transaction
        } else {
            _selectedTransactions.value + transaction
        }
    }


    fun stopSearch() {
        _isSearching.value = false
        _showSearch.value = false
    }

    fun setSelectedDurationFilterChip(chip: DurationFilter?) {
        if (_selectedChip.value != FilterChipState.Scheduled && _selectedChip.value != FilterChipState.Live) {
            _selectedDurationFilterChip.value = chip
        }
    }

    private fun getDurationRange(filter: DurationFilter?): Pair<Long?, Long?> {
        return when (filter) {
            is DurationFilter.Today -> todayRange()
            is DurationFilter.Yesterday -> yesterdayRange()
            is DurationFilter.Last7Days -> last7DaysRange()
            is DurationFilter.Last30Days -> last30DaysRange()
            else -> Pair(null, null)
        }
    }

    fun retryTransaction(transaction: Transaction) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                retryTransactionUseCase(transaction)
            } catch (e: Exception) {
                Log.e(TAG, e.message, e)
            }
        }
    }

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    private fun listenForLiveSearch() {
        viewModelScope.launch {
            _searchText
                .debounce(500)
                .distinctUntilChanged()
                .flatMapLatest { query ->
                    if (query.isBlank()) {
                        _isSearching.value = false
                        flowOf(emptyList())
                    } else {
                        _isSearching.value = true
                        transactionRepository.searchTransaction(query)
                    }
                }
                .onEach { transactions ->
                    _searchedTransactions.value = transactions
                    _isSearching.value = false  // Set searching to false when we get results
                }
                .launchIn(viewModelScope)
        }
    }

    fun clearSearch() {
        _searchText.value = ""
        _searchedTransactions.value = emptyList()
    }

    fun retryFailedSelected() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                selectedTransactions.value.forEach { transaction ->
                    if (transaction.offer == null) {
                        return@forEach
                    }

                    retryTransactionUseCase(transaction)
                }
                stopSelectionMode()
            } catch (e: Exception) {
                Log.e(TAG, e.message.toString())
            }
        }
    }

    fun deleteSelected() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                selectedTransactions.value.forEach { transaction ->
                    deleteTransactionUseCase(transaction.id)
                }
                withContext(Dispatchers.Main) {
                    _selectedTransactions.value = emptySet()
                }
                stopSelectionMode()
            } catch (e: Exception) {
                Log.e(TAG, e.message.toString())
            }
        }
    }

    fun selectAllVisibleTransactions(transactions: List<Transaction>) {
        _selectedTransactions.value += transactions.toSet()
    }
}