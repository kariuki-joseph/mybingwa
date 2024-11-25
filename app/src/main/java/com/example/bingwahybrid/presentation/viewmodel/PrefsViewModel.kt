package com.example.bingwahybrid.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.repository.PrefsRepository
import com.example.bingwahybrid.presentation.navigation.Route
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PrefsViewModel @Inject constructor(
    private val prefsRepository: PrefsRepository,
) : ViewModel() {

    private val _ussdSimSlot = MutableStateFlow(1)
    val ussdSimSlot: StateFlow<Int> = _ussdSimSlot

    private val _paymentSimSlots = MutableStateFlow<List<Int>>(emptyList())
    val paymentSimSlots: StateFlow<List<Int>> = _paymentSimSlots

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage

    private val _initialRoute = MutableStateFlow<Route>(Route.SplashScreen)
    val initialRoute: StateFlow<Route> = _initialRoute

    init {
        viewModelScope.launch {
            _ussdSimSlot.value = prefsRepository.getUssdSimSlot()
            _paymentSimSlots.value = prefsRepository.getPaymentsSimSlots()
        }
    }

    fun setUssdSimSlot(simSlot: Int) {
        _ussdSimSlot.value = simSlot
    }

    fun addPaymentsSimSlot(simSlot: Int) {
        val currentSlots = _paymentSimSlots.value.toMutableList()
        currentSlots.add(simSlot)
        _paymentSimSlots.value = currentSlots
    }

    fun getInitialDestination() {
        viewModelScope.launch(Dispatchers.IO) {
            val isOnBoarded = prefsRepository.isOnBoardingCompleted()
            val isLoggedIn = prefsRepository.getAgentId() != null

            if(isOnBoarded && isLoggedIn){
                _initialRoute.value = Route.PinLogin
            }
            if (isOnBoarded && !isLoggedIn) {
                delay(1500)
                _initialRoute.value = Route.Login
            }
            if(!isOnBoarded && !isLoggedIn){
                delay(200)
                _initialRoute.value = Route.OnboardingScreen1
            }
        }
    }

    fun setOnboardingCompleted() {
        viewModelScope.launch(Dispatchers.IO) {
            prefsRepository.setOnBoardingCompleted()
        }
    }

    fun updateSimSettings() {
        viewModelScope.launch(Dispatchers.IO) {
            prefsRepository.setUssdSimSlot(_ussdSimSlot.value)
            _paymentSimSlots.value.forEach{slot ->
                prefsRepository.addPaymentsSimSlot(slot)
            }
            _snackbarMessage.value = "Sim settings updated"
        }
    }

    fun resetSnackbarMessage() {
        _snackbarMessage.value = null
    }
}