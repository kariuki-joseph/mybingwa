package com.example.bingwahybrid.presentation.customers.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.customers.model.Customer
import com.example.bingwahybrid.domain.customers.repository.CustomerRepository
import com.example.bingwahybrid.domain.enums.LoadingState
import com.example.bingwahybrid.domain.transactions.usecases.ObserveTransactionsUseCase
import com.example.bingwahybrid.domain.usecase.customer.DeleteCustomerUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CustomerInfoViewModel @Inject constructor(
    private val customerRepository: CustomerRepository,
    private val deleteCustomerUseCase: DeleteCustomerUseCase,
    private val observeTransactionsUseCase: ObserveTransactionsUseCase,
) : ViewModel() {
    private val _customer = MutableStateFlow<Customer?>(null)
    val customer: StateFlow<Customer?> = _customer.asStateFlow()

    private val _loadingState = MutableStateFlow<LoadingState>(LoadingState.Idle)
    val loadingState: StateFlow<LoadingState> = _loadingState.asStateFlow()

    private val _isActionLoading = MutableStateFlow(false)
    val isActionLoading: StateFlow<Boolean> = _isActionLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    private val _deleteSuccess = MutableStateFlow(false)
    val deleteSuccess: StateFlow<Boolean> = _deleteSuccess.asStateFlow()

    fun loadCustomer(customerPhone: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _loadingState.value = LoadingState.Loading
            try {
                val loaded = customerRepository.getCustomerByPhoneOrNull(customerPhone)
                if (loaded == null) {
                    _customer.value = null
                    _loadingState.value = LoadingState.Failure(CONTACT_NOT_FOUND_MESSAGE)
                } else {
                    _customer.value = loaded
                    _loadingState.value = LoadingState.Success("")
                }
            } catch (e: Exception) {
                _customer.value = null
                _loadingState.value = LoadingState.Failure(
                    "Could not load contact details. Please try again.",
                )
            }
        }
    }

    fun deleteCustomer() {
        val customer = _customer.value ?: run {
            _errorMessage.value = "Customer not found"
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                _isActionLoading.value = true
                deleteCustomerUseCase(customer)
                observeTransactionsUseCase()
                _deleteSuccess.value = true
                _successMessage.value = "Contact deleted successfully"
            } catch (e: Exception) {
                _errorMessage.value = e.message
            } finally {
                _isActionLoading.value = false
            }
        }
    }

    fun toggleBlockStatus() {
        val customer = _customer.value ?: run {
            _errorMessage.value = "Customer not found"
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                _isActionLoading.value = true
                if (customer.isBlackListed) {
                    customerRepository.removeFromBlackList(customer.phone)
                    _successMessage.value = "You have removed ${customer.name.split(" ").first()} from blacklist"
                } else {
                    customerRepository.addToBlackList(customer.phone)
                    _successMessage.value = "You have blacklisted ${customer.name.split(" ").first()} from receiving offers"
                }
                _customer.value = customerRepository.getCustomerByPhone(customer.phone)
            } catch (e: Exception) {
                _errorMessage.value = e.message
            } finally {
                _isActionLoading.value = false
            }
        }
    }

    fun resetSnackbarMessage() {
        _successMessage.value = null
        _errorMessage.value = null
    }

    fun resetDeleteSuccess() {
        _deleteSuccess.value = false
    }

    companion object {
        const val CONTACT_NOT_FOUND_MESSAGE =
            "This contact is no longer available. It may have been deleted."
    }
}
