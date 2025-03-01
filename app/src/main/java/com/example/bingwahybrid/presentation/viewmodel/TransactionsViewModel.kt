package com.example.bingwahybrid.presentation.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.enums.TransactionType
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.model.Transaction.Companion.isAutoRenewalParentTransaction
import com.example.bingwahybrid.domain.model.Transaction.Companion.isAutoRenewalTransaction
import com.example.bingwahybrid.domain.model.Transaction.Companion.isBalanceCheck
import com.example.bingwahybrid.domain.model.Transaction.Companion.isSubscriptionRenewal
import com.example.bingwahybrid.domain.repository.TransactionRepository
import com.example.bingwahybrid.domain.usecase.ObserveTransactionsUseCase
import com.example.bingwahybrid.domain.usecase.RetryTransactionUseCase
import com.example.bingwahybrid.presentation.dto.DurationFilter
import com.example.bingwahybrid.presentation.dto.FilterChipState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

private const val TAG = "TransactionsViewModel"

@HiltViewModel
class TransactionsViewModel @Inject constructor(
    observeTransactionsUseCase: ObserveTransactionsUseCase,
    private val retryTransactionUseCase: RetryTransactionUseCase,
    private val transactionRepository: TransactionRepository,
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
        val transactions = if (selectedChip is FilterChipState.Live) {
            liveTransactionList
        } else {
            emptyList()
        }

        transactions
            .asSequence()
            .filterNot { it.isAutoRenewalParentTransaction() }
            .filterNot { it.isAutoRenewalTransaction() }
            .filterNot { it.isSubscriptionRenewal() }
            .filterNot { it.isBalanceCheck() }
            .sortedByDescending { it.createdAt }
            .toList()
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())


    val filteredTransactions: StateFlow<List<Transaction>> = combine(
        observeTransactionsUseCase(),
        selectedChip,
        selectedDurationFilterChip
    ) { transactionsMap, selectedChip, selectedDurationFilterChip ->
        transactionsMap.values.toList()
            .filterNot { it.isAutoRenewalParentTransaction() }
            .filterNot { it.isAutoRenewalTransaction() }
            .filterNot { it.isSubscriptionRenewal() }
            .let { filterTransactionStatus(it, selectedChip) }
            .let { filterTransactionDuration(it, selectedDurationFilterChip) }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val pagedTransactions: Flow<PagingData<Transaction>> = transactionRepository.getPagedTransactions()
        .cachedIn(viewModelScope)


    private val _searchedTransactions = MutableStateFlow<List<Transaction>>(emptyList())
    val searchedTransactions: StateFlow<List<Transaction>> = _searchedTransactions

    private val _isSearching = MutableStateFlow(false)
    val isSearching = _isSearching.asStateFlow()

    private val _searchText = MutableStateFlow("")
    val searchText = _searchText.asStateFlow()

    fun updateSearchQuery(query: String) {
        _searchText.value = query
    }

    fun setSelectedChip(chip: FilterChipState) {
        _selectedChip.value = chip
        if (chip == FilterChipState.Scheduled(0) || chip == FilterChipState.Live) {
            _selectedDurationFilterChip.value = null
        }
    }

    fun startSearch() {
        _isSearching.value = true
    }

    fun stopSearch() {
        _isSearching.value = false
    }

    fun setSelectedDurationFilterChip(chip: DurationFilter?) {
        // exclude Scheduled from Duration Filtering
        if (_selectedChip.value != FilterChipState.Scheduled(0) && _selectedChip.value != FilterChipState.Live) {
            _selectedDurationFilterChip.value = chip
        }
    }

    private fun filterTransactionStatus(
        transactions: List<Transaction>,
        chip: FilterChipState,
    ): List<Transaction> {
        return when (chip) {
            is FilterChipState.All -> transactions
            is FilterChipState.Live -> transactions
            is FilterChipState.Failed -> transactions.filter { it.status == TransactionStatus.FAILED }
            is FilterChipState.Successful -> transactions.filter { it.status == TransactionStatus.SUCCESS }
            is FilterChipState.Unmatched -> transactions.filter { it.status == TransactionStatus.UNMATCHED }
            is FilterChipState.Scheduled -> {
                transactions.filter { it.status == TransactionStatus.RESCHEDULED }
            }

            is FilterChipState.SiteLink -> transactions.filter { it.type == TransactionType.SITE_LINK }
        }
    }

    private fun filterTransactionDuration(
        transactions: List<Transaction>,
        chip: DurationFilter?,
    ): List<Transaction> {
        return when (chip) {
            null -> transactions
            is DurationFilter.Today -> transactions.filter { it.createdAt in todayRange() }
            is DurationFilter.Yesterday -> transactions.filter { it.createdAt in yesterdayRange() }
            is DurationFilter.Last7Days -> transactions.filter { it.createdAt in last7DaysRange() }
            is DurationFilter.Last30Days -> transactions.filter { it.createdAt in last30DaysRange() }
        }
    }

    private fun todayRange(): LongRange {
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

        return startOfDay..endOfDay
    }

    private fun yesterdayRange(): LongRange {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_MONTH, -1)
        val startOfDay = calendar.timeInMillis

        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        val endOfDay = calendar.timeInMillis

        return startOfDay..endOfDay
    }

    private fun last7DaysRange(): LongRange {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_MONTH, -7)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfDay = calendar.timeInMillis

        val endOfDay = Calendar.getInstance().timeInMillis

        return startOfDay..endOfDay
    }

    private fun last30DaysRange(): LongRange {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_MONTH, -30)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfDay = calendar.timeInMillis

        val endOfDay = Calendar.getInstance().timeInMillis

        return startOfDay..endOfDay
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

    fun searchTransactions(query: String) {
        val trimmedQuery = query.trim()
        if (trimmedQuery.isBlank()) {
            return
        }

        viewModelScope.launch {
            _searchedTransactions.value = transactionRepository.searchTransaction(trimmedQuery)
        }
    }

    fun clearSearch() {
        _searchText.value = ""
        _searchedTransactions.value = emptyList()
    }

}