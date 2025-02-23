package com.example.bingwahybrid.data.repository

import android.util.Log
import com.example.bingwahybrid.data.local.dao.TransactionDao
import com.example.bingwahybrid.data.mappers.toDomain
import com.example.bingwahybrid.data.mappers.toEntity
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.Customer
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.repository.CustomerRepository
import com.example.bingwahybrid.domain.repository.OfferRepository
import com.example.bingwahybrid.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import java.util.concurrent.PriorityBlockingQueue

private const val TAG = "TransactionRepositoryImpl"

class TransactionRepositoryImpl(
    private val transactionDao: TransactionDao,
    private val customerRepository: CustomerRepository,
    private val offerRepository: OfferRepository,
) : TransactionRepository {
    override val transactionQueue = PriorityBlockingQueue<Transaction>()

    override val transactions: Flow<List<Transaction>> = transactionDao.getTransactions()
        .map { transactionEntities ->
            transactionEntities.map { entity ->
                val customer = customerRepository.getCustomerById(entity.customerId)
                val offer = entity.offerId?.let { offerRepository.getOfferById(it) }
                entity.toDomain(customer, offer)
            }.sortedByDescending { it.createdAt }
        }

    override suspend fun getTransactions() {
        transactionDao.getTransactions()
    }

    override suspend fun createTransaction(transaction: Transaction) {
        try {
            if (transaction.mpesaCode != null) {
                val existingTransaction =
                    transactionDao.getTransactionByMpesaCode(transaction.mpesaCode)
                if (existingTransaction != null) {
                    throw Exception("Existing transaction with same M-Pesa code exists. Aborting")
                }
            }

            transactionDao.insert(transaction.toEntity())
        } catch (e: Exception) {
            Log.e(TAG, e.message, e)
            throw e
        }
    }

    override suspend fun getTransactionsByStatus(transactionStatus: TransactionStatus): List<Transaction> {
        try {
            val pendingTransactions = transactionDao.getTransactionsByStatus(transactionStatus)

            return pendingTransactions.map {
                val customer = customerRepository.getCustomerById(it.customerId)
                val offer = it.offerId?.let { it1 -> offerRepository.getOfferById(it1) }
                it.toDomain(customer, offer)
            }
        } catch (e: Exception) {
            Log.e(TAG, "getTransactionsByStatus", e)
            throw e
        }
    }

    override suspend fun getTransactionsForCustomer(customer: Customer): List<Transaction> {
        return transactionDao.getTransactionsByCustomerId(customer.id).map {
            val offer = it.offerId?.let { offerId -> offerRepository.getOfferById(offerId) }
            it.toDomain(customer, offer)
        }
    }

    override suspend fun deleteTransactionsForCustomer(customer: Customer) {
        try {
            transactionDao.deleteTransactionsForCustomer(customer.id)
            getTransactions()
        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            throw e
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
        val transactions = transactionDao.getScheduledTransactionsForTransactionId(transactionId)

        return transactions.map { transaction ->
            val customer = customerRepository.getCustomerById(transaction.customerId)
            val offer = transaction.offerId?.let { offerRepository.getOfferById(it) }
            transaction.toDomain(customer, offer)
        }
    }

    override suspend fun getTransactionById(transactionId: UUID): Transaction? {
        val transaction = transactionDao.getTransactionById(transactionId) ?: return null

        val customer = customerRepository.getCustomerById(transaction.customerId)
        val offer = transaction.offerId?.let { offerRepository.getOfferById(it) }
        return transaction.toDomain(customer, offer)
    }

    override suspend fun getTransactionByMpesaCode(mpesaCode: String): Transaction? {
        val transaction = transactionDao.getTransactionByMpesaCode(mpesaCode) ?: return null
        val customer = customerRepository.getCustomerById(transaction.customerId)
        val offer = transaction.offerId?.let { offerRepository.getOfferById(it) }
        return transaction.toDomain(customer, offer)
    }

    override suspend fun updateTransactionStatus(transactionId: UUID, status: TransactionStatus) {
        transactionDao.updateTransactionStatus(transactionId, status)
    }

    override suspend fun updateTransactionResponse(transactionId: UUID, responseMessage: String) {
        transactionDao.updateTransactionResponse(transactionId, responseMessage)
    }

    override suspend fun deleteTransaction(id: UUID) {
        try {
            transactionDao.deleteTransaction(id)
        } catch (e: Exception) {
            Log.e(TAG, "deleteTransaction", e)
            throw e
        }
    }

    override suspend fun getLastTransactionForCustomer(customer: Customer): Transaction? {
        try {
            val transaction = transactionDao.getLastTransactionForCustomer(customer.id)
            val offer = transaction?.offerId?.let { offerRepository.getOfferById(it) }
            return transaction?.toDomain(customer, offer)
        } catch (e: Exception) {
            Log.e(TAG, "getLastTransactionForCustomer", e)
            throw e
        }
    }

    override suspend fun incrementRetriesForTransaction(transactionId: UUID) {
        transactionDao.incrementRetries(transactionId)
    }

    override suspend fun resetRetriesForTransactionId(transactionId: UUID) {
        try {
            transactionDao.resetRetriesForTransactionId(transactionId)
        } catch (e: Exception) {
            Log.e(TAG, "resetRetriesForTransaction", e)
            throw e
        }
    }
}