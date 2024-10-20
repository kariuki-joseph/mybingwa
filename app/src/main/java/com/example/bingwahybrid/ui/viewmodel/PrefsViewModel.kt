package com.example.bingwahybrid.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.data.repository.PrefsRepository
import com.example.bingwahybrid.utils.SnackbarManager
import dagger.hilt.android.lifecycle.HiltViewModel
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

    fun isOnboardingCompleted(): Boolean {
        return prefsRepository.isOnBoardingCompleted()
    }

    fun setOnboardingCompleted() {
        prefsRepository.setOnBoardingCompleted()
    }

    fun updateSimSettings() {
        viewModelScope.launch {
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