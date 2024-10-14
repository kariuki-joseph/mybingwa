package com.example.bingwahybrid.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.data.repository.PrefsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PrefsViewModel @Inject constructor(
    private val prefsRepository: PrefsRepository
): ViewModel() {
    fun setOnboardingCompleted() {
        viewModelScope.launch {
            prefsRepository.setOnBoardingCompleted()
        }
    }

    fun isOnboardingCompleted(): Boolean {
        return prefsRepository.isOnBoardingCompleted()
    }

}