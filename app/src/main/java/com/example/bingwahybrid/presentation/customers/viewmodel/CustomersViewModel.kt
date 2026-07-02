package com.example.bingwahybrid.presentation.customers.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.customers.model.Customer
import com.example.bingwahybrid.domain.customers.repository.CustomerRepository
import com.example.bingwahybrid.domain.customers.usecases.GetCustomersUseCase
import com.example.bingwahybrid.domain.transactions.usecases.ObserveTransactionsUseCase
import com.example.bingwahybrid.domain.usecase.customer.DeleteCustomerUseCase
import com.example.bingwahybrid.domain.usecase.customer.UpdateCustomerInfoUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CustomersViewModel @Inject constructor(
    private val getCustomersUseCase: GetCustomersUseCase,
    private val customerRepository: CustomerRepository,
    private val updateCustomerInfoUseCase: UpdateCustomerInfoUseCase,
    private val deleteCustomerUseCase: DeleteCustomerUseCase,
    private val observeTransactionsUseCase: ObserveTransactionsUseCase,
) : ViewModel() {
    val customers: StateFlow<List<Customer>> = getCustomersUseCase.customer

    private val _selectedCustomer = MutableStateFlow<Customer?>(null)

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage

    private val _displayCustomerName = MutableStateFlow("")
    val displayCustomerName: StateFlow<String> = _displayCustomerName

    private val _editSuccess = MutableStateFlow(false)
    val editSuccess: StateFlow<Boolean> = _editSuccess

    private val _deleteSuccess = MutableStateFlow(false)
    val deleteSuccess: StateFlow<Boolean> = _deleteSuccess

    init {
        fetchCustomers()
    }

    private fun fetchCustomers() {
        viewModelScope.launch(Dispatchers.IO) {
            getCustomersUseCase()
        }
    }

    fun onCustomerNameChanged(name: String) {
        _displayCustomerName.value = name
    }

    fun loadCustomerByPhone(customerPhone: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _isLoading.value = true
                val customer = customerRepository.getCustomerByPhone(customerPhone)
                _selectedCustomer.value = customer
                _displayCustomerName.value = customer.name
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Customer not found"
                _selectedCustomer.value = null
                _displayCustomerName.value = ""
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateCustomer() {
        val customer = _selectedCustomer.value
        if (customer == null) {
            _errorMessage.value = "You have not selected any customer"
            return
        }

        val name = _displayCustomerName.value.trim()
        if (name.isEmpty()) {
            _errorMessage.value = "Customer name cannot be empty"
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                _isLoading.value = true
                updateCustomerInfoUseCase(customer.copy(name = name))
                fetchCustomers()
                _selectedCustomer.value = null
                _editSuccess.value = true
                _successMessage.value = "Customer updated successfully"
            } catch (e: Exception) {
                _errorMessage.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteCustomer() {
        val customer = _selectedCustomer.value
        if (customer == null) {
            _errorMessage.value = "You need to select a customer first"
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                _isLoading.value = true
                deleteCustomerUseCase(customer)
                fetchCustomers()
                observeTransactionsUseCase()

                _selectedCustomer.value = null
                _deleteSuccess.value = true
                _successMessage.value = "Customer deleted successfully"
            } catch (e: Exception) {
                _errorMessage.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun resetSnackbarMessage() {
        _successMessage.value = null
    }

    fun resetEditSuccess() {
        _editSuccess.value = false
    }

    fun resetDeleteSuccess() {
        _deleteSuccess.value = false
    }
}
