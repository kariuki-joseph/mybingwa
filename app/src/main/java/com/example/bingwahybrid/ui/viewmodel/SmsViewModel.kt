package com.example.bingwahybrid.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.bingwahybrid.data.models.TransactionDetails
import com.example.bingwahybrid.services.SmsListener
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SmsViewModel @Inject constructor(): ViewModel(), SmsListener {

    private val _transactions = MutableLiveData<List<TransactionDetails>>(emptyList())
    val transactions: LiveData<List<TransactionDetails>> get() = _transactions

    override fun onMessageReceived(transaction: TransactionDetails) {
        _transactions.postValue(_transactions.value?.plus(transaction))
        println("Transaction received: $transaction")
    }
}