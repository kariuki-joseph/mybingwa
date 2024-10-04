package com.example.bingwahybrid.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.bingwahybrid.data.models.TransactionDetails
import com.example.bingwahybrid.data.repository.TransactionRepository
import com.example.bingwahybrid.services.SmsListener
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SmsViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository
): ViewModel(), SmsListener {

    override fun onMessageReceived(transaction: TransactionDetails) {
        transactionRepository.addTransaction(transaction)
    }
}