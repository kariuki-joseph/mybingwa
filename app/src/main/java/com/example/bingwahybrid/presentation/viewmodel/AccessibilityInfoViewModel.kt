package com.example.bingwahybrid.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.settings.repository.AccessibilityRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AccessibilityInfoViewModel @Inject constructor(
    private val accessibilityRepository: AccessibilityRepository,
) : ViewModel() {

    fun openAccessibilitySettings() {
        viewModelScope.launch {
            accessibilityRepository.requestOpenAccessibilitySettings()
        }
    }
}