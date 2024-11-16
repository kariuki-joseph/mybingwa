package com.example.bingwahybrid.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.model.Customer
import com.example.bingwahybrid.domain.usecase.GetCustomersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CustomersViewModel @Inject constructor(
    private val getCustomersUseCase: GetCustomersUseCase,
) : ViewModel() {
    val customers: StateFlow<List<Customer>> = getCustomersUseCase.customer

    init {
        fetchCustomers()
    }

    private fun fetchCustomers() {
        viewModelScope.launch(Dispatchers.IO) {
            getCustomersUseCase()
        }
    }
}