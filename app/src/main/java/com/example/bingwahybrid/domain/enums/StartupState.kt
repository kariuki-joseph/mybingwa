package com.example.bingwahybrid.domain.enums

sealed class StartupState {
    data object Idle : StartupState()
    data object Loading : StartupState()
    data object Success : StartupState()
    data class Error(val message: String) : StartupState()
}
