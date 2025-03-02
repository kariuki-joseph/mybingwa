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
import com.example.bingwahybrid.domain.usecase.RetryTransactionUseCase
import com.example.bingwahybrid.presentation.dto.DurationFilter
import com.example.bingwahybrid.presentation.dto.FilterChipState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

private const val TAG = "TransactionsViewModel"

@HiltViewModel
class TransactionsViewModel @Inject constructor(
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

    @OptIn(ExperimentalCoroutinesApi::class)
    val pagedTransactions: Flow<PagingData<Transaction>> =
        combine(_selectedChip, _selectedDurationFilterChip) { chip, duration ->
            val (startDate, endDate) = getDurationRange(duration)
            val status = when (chip) {
                is FilterChipState.Failed -> TransactionStatus.FAILED
                is FilterChipState.Successful -> TransactionStatus.SUCCESS
                is FilterChipState.Unmatched -> TransactionStatus.UNMATCHED
                is FilterChipState.Scheduled -> TransactionStatus.RESCHEDULED
                is FilterChipState.SiteLink -> null
                else -> null
            }

            val type = when(chip){
                is FilterChipState.SiteLink -> TransactionType.SITE_LINK
                else -> null
            }

            transactionRepository.getPagedTransactions(status, type, startDate, endDate)
        }.flatMapLatest { it }.cachedIn(viewModelScope)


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

    private fun todayRange(): Pair<Long, Long> {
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

        return startOfDay to endOfDay
    }

    private fun yesterdayRange(): Pair<Long, Long> {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_MONTH, -1)
        val startOfDay = calendar.timeInMillis

        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        val endOfDay = calendar.timeInMillis

        return startOfDay to endOfDay
    }

    private fun last7DaysRange(): Pair<Long, Long> {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_MONTH, -7)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfDay = calendar.timeInMillis

        val endOfDay = Calendar.getInstance().timeInMillis

        return startOfDay to endOfDay
    }

    private fun last30DaysRange(): Pair<Long, Long> {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_MONTH, -30)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfDay = calendar.timeInMillis

        val endOfDay = Calendar.getInstance().timeInMillis

        return startOfDay to endOfDay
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

    fun searchTransactions(query: String) {
        val trimmedQuery = query.trim()
        if (trimmedQuery.isBlank()) {
            clearSearch()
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