package com.example.bingwahybrid.domain.enums

sealed class DeleteState {
    data object Idle : DeleteState()
    data object Deleting : DeleteState()
    data object Deleted : DeleteState()
    data class Failed(val error: String) : DeleteState()
}