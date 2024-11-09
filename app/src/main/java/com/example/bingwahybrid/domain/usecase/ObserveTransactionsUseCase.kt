package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.domain.repository.CustomerRepository
import com.example.bingwahybrid.domain.repository.OfferRepository
import com.example.bingwahybrid.domain.repository.TransactionRepository
import com.example.bingwahybrid.presentation.dto.TransactionDTO
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

class ObserveTransactionsUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val customerRepository: CustomerRepository,
    private val offerRepository: OfferRepository,
) {

    private val _transactions = MutableStateFlow<List<TransactionDTO>>(emptyList())
    val transactions: StateFlow<List<TransactionDTO>> = _transactions.asStateFlow()

    suspend operator fun invoke() {
        transactionRepository.getTransactions()
        transactionRepository.transactions.collect { transactions ->
            val detailsList = transactions.map { transaction ->
                val offer = transaction.offerId?.let { offerRepository.getOfferById(it) }
                val customer = customerRepository.getCustomerById(transaction.customerId)
                TransactionDTO(transaction, customer!!, offer)
            }
            _transactions.value = detailsList
        }
    }

}