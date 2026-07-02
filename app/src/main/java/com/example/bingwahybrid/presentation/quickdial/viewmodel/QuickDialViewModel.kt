package com.example.bingwahybrid.presentation.quickdial.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.enums.TransactionType
import com.example.bingwahybrid.domain.customers.model.Customer
import com.example.bingwahybrid.domain.offers.model.Offer
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.transactions.usecases.CreateTransactionUseCase
import com.example.bingwahybrid.domain.transactions.engine.DialUssdUseCase
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import com.example.bingwahybrid.domain.customers.usecases.GetCustomersUseCase
import com.example.bingwahybrid.domain.customers.usecases.GetOrCreateCustomerUseCase
import com.example.bingwahybrid.domain.transactions.usecases.ObserveTransactionStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

private const val TAG = "QuickDialViewModel"

@HiltViewModel
class QuickDialViewModel @Inject constructor(
    private val dialUssdUseCase: DialUssdUseCase,
    private val getCustomersUseCase: GetCustomersUseCase,
    private val offerRepository: OfferRepository,
    private val getOrCreateCustomerUseCase: GetOrCreateCustomerUseCase,
    private val createTransactionUseCase: CreateTransactionUseCase,
    private val observeTransactionStatusUseCase: ObserveTransactionStatusUseCase,
) : ViewModel() {
    private var observeTransactionJob: Job? = null

    val customers: StateFlow<List<Customer>> = getCustomersUseCase.customer

    private val _offers = MutableStateFlow<List<Offer>>(emptyList())
    val offers: StateFlow<List<Offer>> = _offers.asStateFlow()

    private val _customerPhone = MutableStateFlow("")
    val customerPhone: StateFlow<String> = _customerPhone.asStateFlow()

    private val _isDialing = MutableStateFlow(false)
    val isDialing: StateFlow<Boolean> = _isDialing.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _ussdDialSuccess = MutableStateFlow(false)
    val ussdDialSuccess: StateFlow<Boolean> = _ussdDialSuccess.asStateFlow()

    private val _selectedOffer = MutableStateFlow<Offer?>(null)
    val selectedOffer: StateFlow<Offer?> = _selectedOffer

    private val _ussdResponse = MutableStateFlow<String?>(null)
    val ussdResponse: StateFlow<String?> = _ussdResponse

    init {
        viewModelScope.launch(Dispatchers.IO) {
            getCustomersUseCase()
            loadOffers()
        }
    }

    fun onSelectOffer(offer: Offer?) {
        _selectedOffer.value = offer
    }

    fun onCustomerPhoneChanged(phone: String) {
        _customerPhone.value = phone
    }

    fun dial() {
        if (_isDialing.value) {
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val customerPhone = "0" + _customerPhone.value.takeLast(9)
                val selectedOffer = _selectedOffer.value

                if (customerPhone.isEmpty()) {
                    throw Exception("Customer phone cannot be empty")
                }
                if (customerPhone.length < 10) {
                    throw Exception("Phone number too short")
                }
                if (selectedOffer == null) {
                    throw Exception("You have not selected any offer")
                }


                val customer = getOrCreateCustomerUseCase(customerPhone, customerPhone)
                val transaction = Transaction(
                    id = UUID.randomUUID(),
                    amount = selectedOffer.price,
                    customer = customer,
                    mpesaMessage = "Unavailable: Reason - QuickDial",
                    type = TransactionType.QUICK_DIAL,
                    offer = selectedOffer,
                )

                createTransactionUseCase(transaction)

                _ussdDialSuccess.value = false
                _isDialing.value = true
                _ussdResponse.value = null

                observeTransactionJob?.cancel()
                observeTransactionJob = observeTransactionStatusUseCase(transaction.id)
                    .onEach { (success, message) ->
                        _isDialing.value = false
                        _ussdDialSuccess.value = success
                        _ussdResponse.value = message
                        if (success) {
                            _customerPhone.value = ""
                            _selectedOffer.value = null
                        }

                        observeTransactionJob?.cancel()
                    }
                    .launchIn(viewModelScope)

                dialUssdUseCase(transaction)

            } catch (e: Exception) {
                observeTransactionJob?.cancel()
                _ussdDialSuccess.value = false
                _isDialing.value = false
                _errorMessage.value = e.message
            }
        }
    }

    private fun loadOffers() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val offers = offerRepository.getAllOffers()
                _offers.value = offers
            } catch (e: Exception) {
                _errorMessage.value = e.message
            }
        }
    }

    fun resetSnackBarMessage() {
        _errorMessage.value = null
    }

    fun resetUssdResponse() {
        _ussdResponse.value = null
    }
}