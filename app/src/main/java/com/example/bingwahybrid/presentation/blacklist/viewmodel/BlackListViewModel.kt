package com.example.bingwahybrid.presentation.blacklist.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.customers.model.Customer
import com.example.bingwahybrid.domain.customers.repository.CustomerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BlackListViewModel @Inject constructor(
    private val customerRepository: CustomerRepository,
) : ViewModel() {

    val blackList: StateFlow<List<Customer>> = customerRepository.getBlackListedCustomers()
        .stateIn(
            viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    private val _allCustomers = MutableStateFlow<List<Customer>>(emptyList())
    val allCustomers: StateFlow<List<Customer>> = _allCustomers.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching = _isSearching.asStateFlow()

    private val _searchedCustomers = MutableStateFlow<List<Customer>>(emptyList())
    val searchedCustomers: StateFlow<List<Customer>> = _searchedCustomers.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()


    init {
        fetchAllCustomers()
        listenForLiveSearch()
    }

    private fun fetchAllCustomers() {
        viewModelScope.launch(Dispatchers.IO) {
            _allCustomers.value = customerRepository.getAllCustomers()
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun startSearch() {
        _isSearching.value = true
    }

    fun stopSearch() {
        _isSearching.value = false
        clearSearch()
    }

    fun clearSearch() {
        _searchQuery.value = ""
        _searchedCustomers.value = emptyList()
    }

    fun removeFromBlackList(customerPhone: String) {
        viewModelScope.launch(Dispatchers.IO) {
            customerRepository.removeFromBlackList(customerPhone)
            fetchAllCustomers()
        }
    }

    fun addToBlackList(customerPhone: String) {
        viewModelScope.launch(Dispatchers.IO) {
            customerRepository.addToBlackList(customerPhone)
            fetchAllCustomers()
        }
    }

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    private fun listenForLiveSearch() {
        viewModelScope.launch {
            _searchQuery
                .debounce(500)
                .distinctUntilChanged()
                .flatMapLatest { query ->
                    if (query.isBlank()) {
                        flowOf(emptyList())
                    } else {
                        _isSearching.value = true
                        customerRepository.searchCustomer(query)
                    }
                }
                .onEach { transactions ->
                    _searchedCustomers.value = transactions
                }
                .launchIn(viewModelScope)
        }
    }
}