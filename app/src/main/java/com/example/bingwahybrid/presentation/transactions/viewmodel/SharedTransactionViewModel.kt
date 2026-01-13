package com.example.bingwahybrid.presentation.transactions.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID

class SharedTransactionViewModel : ViewModel() {
    private val _deletedTransactionId = MutableStateFlow<UUID?>(null)
    val deletedTransactionId: StateFlow<UUID?> = _deletedTransactionId

    fun setDeletedTransactionId(transactionId: UUID) {
        _deletedTransactionId.value = transactionId
    }
}
