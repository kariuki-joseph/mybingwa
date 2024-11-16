package com.example.bingwahybrid.data.repository

import com.example.bingwahybrid.data.local.dao.TransactionDao
import com.example.bingwahybrid.data.enums.TransactionStatus
import com.example.bingwahybrid.data.local.dao.ScheduledTransactionDao
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.data.local.entity.TransactionEntity
import com.example.bingwahybrid.data.mappers.toDomain
import com.example.bingwahybrid.data.mappers.toEntity
import com.example.bingwahybrid.data.mappers.toScheduledTransactionEntity
import com.example.bingwahybrid.data.mappers.toTransaction
import com.example.bingwahybrid.domain.model.Customer
import com.example.bingwahybrid.domain.repository.CustomerRepository
import com.example.bingwahybrid.domain.repository.OfferRepository
import com.example.bingwahybrid.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID

class TransactionRepositoryImpl(
    private val transactionDao: TransactionDao,
    private val scheduledTransactionDao: ScheduledTransactionDao,
    private val customerRepository: CustomerRepository,
    private val offerRepository: OfferRepository,
) : TransactionRepository {
    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    override val transactions: StateFlow<List<Transaction>> get() = _transactions

    override suspend fun createTransaction(transaction: Transaction) {
        transactionDao.insert(transaction.toEntity())
        _transactions.value += transaction
    }

    override suspend fun createScheduledTransaction(transaction: Transaction): Long {
        return scheduledTransactionDao.insert(transaction.toScheduledTransactionEntity())
    }

    override suspend fun getTransactions() {
        val transactions = transactionDao.getTransactions()
        _transactions.value = transactions.map {
            val customer = customerRepository.getCustomerById(it.customerId)
            val offer = it.offerId?.let { it1 -> offerRepository.getOfferById(it1) }
            it.toDomain(customer, offer)
        }
    }

    override suspend fun getTransactionsForCustomer(customer: Customer): List<Transaction> {
        return transactionDao.getTransactionsByCustomerId(customer.id).map {
            val offer = it.offerId?.let { offerId -> offerRepository.getOfferById(offerId) }
            it.toDomain(customer, offer)
        }
    }

    override suspend fun getTransactionsBetween(startTime: Long, endTime: Long): List<Transaction> {
        return transactionDao.getTransactionsBetween(startTime, endTime).map {
            val customer = customerRepository.getCustomerById(it.customerId)
            val offer = it.offerId?.let { offerId -> offerRepository.getOfferById(offerId) }
            it.toDomain(customer, offer)
        }
    }

    override suspend fun getScheduledTransactionsForTransactionId(transactionId: UUID): List<Transaction> {
        val parentTransaction = transactionDao.getTransactionById(transactionId)
        val customer = customerRepository.getCustomerById(parentTransaction.customerId)
        val offer = parentTransaction.offerId?.let { offerRepository.getOfferById(it) }
        if (offer == null) return emptyList()
        return scheduledTransactionDao.getTransactionsForTransactionId(transactionId)
            .map { it.toTransaction(customer, offer) }
    }

    override suspend fun getTransactionById(transactionId: UUID): Transaction {
        val transaction = transactionDao.getTransactionById(transactionId)
        val customer = customerRepository.getCustomerById(transaction.customerId)
        val offer = transaction.offerId?.let { offerRepository.getOfferById(it) }
        return transaction.toDomain(customer, offer)
    }

    override suspend fun updateTransactionStatus(transactionId: UUID, status: TransactionStatus) {
        val transaction: TransactionEntity = transactionDao.getTransactionById(transactionId)
        transaction.let {
            it.status = status
            transactionDao.update(it)
            _transactions.value = _transactions.value.map { transaction ->
                if (transaction.id == transactionId) {
                    transaction.copy(status = status)
                } else {
                    transaction
                }
            }
        }
    }

    override suspend fun updateScheduledTransactionStatus(
        transactionId: Long,
        status: TransactionStatus,
    ) {
        scheduledTransactionDao.updateTransactionStatus(transactionId, status)
    }

    override suspend fun updateTransactionResponse(transactionId: UUID, responseMessage: String) {
        val transaction = transactionDao.getTransactionById(transactionId)
        transaction.let {
            it.responseMessage = responseMessage
            transactionDao.update(it)
            _transactions.value = _transactions.value.map { transaction ->
                if (transaction.id == transactionId) {
                    transaction.copy(responseMessage = responseMessage)
                } else {
                    transaction
                }
            }
        }
    }

    override suspend fun updateScheduledTransactionResponse(
        transactionId: Long,
        responseMessage: String,
    ) {
        scheduledTransactionDao.updateTransactionResponse(transactionId, responseMessage)
    }

    override suspend fun deleteTransaction(id: UUID) {
        transactionDao.deleteTransaction(id)
        _transactions.value = _transactions.value.filter { it.id != id }
    }

    override suspend fun deleteScheduledTransaction(id: Long) {
        scheduledTransactionDao.deleteTransaction(id)
    }

}