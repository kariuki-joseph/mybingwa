package com.example.bingwahybrid.data.repository

import com.example.bingwahybrid.data.dao.CustomerDao
import com.example.bingwahybrid.data.dao.OfferDao
import com.example.bingwahybrid.data.dao.TransactionDao
import com.example.bingwahybrid.data.enums.TransactionStatus
import com.example.bingwahybrid.data.models.CustomerEntity
import com.example.bingwahybrid.data.models.Offer
import com.example.bingwahybrid.data.models.Transaction
import com.example.bingwahybrid.data.models.TransactionDetails
import com.example.bingwahybrid.data.models.TransactionDetailsImpl
import com.example.bingwahybrid.data.models.TransactionEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID

class TransactionRepository(
    private val transactionDao: TransactionDao,
    private val customerDao: CustomerDao,
    private val offerDao: OfferDao
) {
    private val _transactions = MutableStateFlow<List<TransactionDetailsImpl>>(emptyList())
    val transactions: StateFlow<List<TransactionDetails>> get() = _transactions

    suspend fun insertTransaction(transaction: Transaction) {
        return transactionDao.insert(transaction as TransactionEntity)
    }

    suspend fun getTransactionsWithDetails() {
    val transactionsWithDetails = transactionDao.getTransactionsWithDetails()
        .map { transactionWithDetails ->
            TransactionDetailsImpl(
                transactionId = transactionWithDetails.transaction.id,
                customerName = transactionWithDetails.customer.name,
                offerName = transactionWithDetails.offer?.name ?: "Invalid Offer",
                price = transactionWithDetails.transaction.amount,
                responseMessage = transactionWithDetails.transaction.responseMessage,
                status = transactionWithDetails.transaction.status,
                time = transactionWithDetails.transaction.time
            )
        }
    _transactions.value = transactionsWithDetails
}

    fun addTransaction(transaction: TransactionDetails) {
        val transactionDetailsImpl = transaction as TransactionDetailsImpl
        val currentTransactions = _transactions.value.toMutableList()

        // Check if the transaction ID already exists
        if (currentTransactions.none { it.transactionId == transactionDetailsImpl.transactionId }) {
            currentTransactions.add(transactionDetailsImpl)
            _transactions.value = currentTransactions
        }
    }

    suspend fun updateTransactionStatus(transactionId: UUID, status: TransactionStatus) {
        val transaction = transactionDao.getTransactionById(transactionId)
        transaction?.let {
            it.status = status
            transactionDao.update(it)
            _transactions.value = _transactions.value.map { transactionDetailsImpl ->
                if (transactionDetailsImpl.transactionId == transactionId) {
                    transactionDetailsImpl.copy(status = status)
                } else {
                    transactionDetailsImpl
                }
            }
        }
    }

    suspend fun updateTransactionResponse(transactionId: UUID, responseMessage: String) {
        val transaction = transactionDao.getTransactionById(transactionId)
        transaction?.let {
            it.responseMessage = responseMessage
            transactionDao.update(it)
            _transactions.value = _transactions.value.map { transactionDetailsImpl ->
                if (transactionDetailsImpl.transactionId == transactionId) {
                    transactionDetailsImpl.copy(responseMessage = responseMessage)
                } else {
                    transactionDetailsImpl
                }
            }
        }
    }

    suspend fun getTransactionWithDetailsById(transactionId: UUID): TransactionDetails? {
        return transactionDao.getTransactionsWithDetailsById(transactionId)
    }

    suspend fun getCustomerByTransactionId(transactionId: UUID): CustomerEntity? {
        val transaction = transactionDao.getTransactionById(transactionId)
        return transaction?.let {
            customerDao.getCustomerById(it.customerId)
        }
    }

    suspend fun getTransactionById(transactionId: UUID): Transaction? {
        return transactionDao.getTransactionById(transactionId)
    }

    suspend fun getOfferByTransactionId(transactionId: UUID): Offer? {
        val transaction = transactionDao.getTransactionById(transactionId)
        return transaction?.let {
            it.offerId?.let { it1 -> offerDao.getOfferById(it1) }
        }
    }
}