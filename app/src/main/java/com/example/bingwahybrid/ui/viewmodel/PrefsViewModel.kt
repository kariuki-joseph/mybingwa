package com.example.bingwahybrid.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.data.repository.PrefsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PrefsViewModel @Inject constructor(
    private val prefsRepository: PrefsRepository
): ViewModel() {

    private val _ussdSimSlot = MutableStateFlow(1)
    val ussdSimSlot: StateFlow<Int> = _ussdSimSlot

    private val _paymentSimSlots = MutableStateFlow<List<Int>>(emptyList())
    val paymentSimSlots: StateFlow<List<Int>> = _paymentSimSlots

    init {
        viewModelScope.launch {
            _ussdSimSlot.value = prefsRepository.getUssdSimSlot()
            _paymentSimSlots.value = prefsRepository.getPaymentsSimSlots()
        }
    }

    fun setUssdSimSlot(simSlot: Int) {
        viewModelScope.launch {
            prefsRepository.setUssdSimSlot(simSlot)
            _ussdSimSlot.value = simSlot
        }
    }

    fun addPaymentsSimSlot(simSlot: Int) {
        viewModelScope.launch {
            prefsRepository.addPaymentsSimSlot(simSlot)
            _paymentSimSlots.value = prefsRepository.getPaymentsSimSlots()
        }
    }

    fun isOnboardingCompleted(): Boolean {
        return prefsRepository.isOnBoardingCompleted()
    }

    fun setOnboardingCompleted() {
        prefsRepository.setOnBoardingCompleted()
    }
}