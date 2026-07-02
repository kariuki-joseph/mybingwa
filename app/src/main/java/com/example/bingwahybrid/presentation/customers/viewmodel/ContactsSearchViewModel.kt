package com.example.bingwahybrid.presentation.customers.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.customers.model.Customer
import com.example.bingwahybrid.domain.customers.repository.CustomerRepository
import com.example.bingwahybrid.domain.transactions.usecases.ObserveTransactionsUseCase
import com.example.bingwahybrid.domain.usecase.customer.DeleteCustomerUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class ContactsSearchViewModel @Inject constructor(
    private val customerRepository: CustomerRepository,
    private val deleteCustomerUseCase: DeleteCustomerUseCase,
    private val observeTransactionsUseCase: ObserveTransactionsUseCase,
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectionMode = MutableStateFlow(false)
    val selectionMode: StateFlow<Boolean> = _selectionMode.asStateFlow()

    private val _selectedCustomerPhones = MutableStateFlow<Set<String>>(emptySet())
    val selectedCustomerPhones: StateFlow<Set<String>> = _selectedCustomerPhones.asStateFlow()

    private val _isDeleting = MutableStateFlow(false)
    val isDeleting: StateFlow<Boolean> = _isDeleting.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val debouncedSearchQuery = _searchQuery
        .debounce(300)
        .distinctUntilChanged()
        .stateIn(
            viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = "",
        )

    val isSearchDebouncing: StateFlow<Boolean> = combine(_searchQuery, debouncedSearchQuery) { raw, debounced ->
        raw.trim() != debounced.trim()
    }.stateIn(
        viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false,
    )

    val customers: StateFlow<List<Customer>> = debouncedSearchQuery
        .flatMapLatest { query ->
            customerRepository.observeCustomersDirectory(query)
                .onStart { _isLoading.value = true }
        }
        .onEach { _isLoading.value = false }
        .stateIn(
            viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun clearSearchQuery() {
        _searchQuery.value = ""
    }

    fun onCustomerLongPress(customer: Customer) {
        if (!_selectionMode.value) {
            _selectionMode.value = true
        }
        toggleSelectedCustomer(customer)
    }

    fun onCustomerClick(customer: Customer) {
        if (_selectionMode.value) {
            toggleSelectedCustomer(customer)
        }
    }

    fun toggleSelectedCustomer(customer: Customer) {
        _selectedCustomerPhones.value = _selectedCustomerPhones.value.toMutableSet().apply {
            if (contains(customer.phone)) {
                remove(customer.phone)
            } else {
                add(customer.phone)
            }
        }
    }

    fun isCustomerSelected(phone: String): Boolean {
        return _selectedCustomerPhones.value.contains(phone)
    }

    fun exitSelectionMode() {
        _selectionMode.value = false
        _selectedCustomerPhones.value = emptySet()
    }

    fun selectAllVisibleCustomers(customers: List<Customer>) {
        _selectedCustomerPhones.value = customers.map { it.phone }.toSet()
    }

    fun deleteSelectedCustomers(onComplete: () -> Unit) {
        val phones = _selectedCustomerPhones.value
        if (phones.isEmpty()) return

        viewModelScope.launch(Dispatchers.IO) {
            try {
                _isDeleting.value = true
                phones.forEach { phone ->
                    val customer = customerRepository.getCustomerByPhoneOrNull(phone) ?: return@forEach
                    deleteCustomerUseCase(customer)
                }
                observeTransactionsUseCase()
                exitSelectionMode()
                onComplete()
            } finally {
                _isDeleting.value = false
            }
        }
    }
}
