package com.example.bingwahybrid.data.repository

import com.example.bingwahybrid.data.local.dao.TransactionDao
import com.example.bingwahybrid.data.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.data.local.entity.TransactionEntity
import com.example.bingwahybrid.data.mappers.toDomain
import com.example.bingwahybrid.data.mappers.toEntity
import com.example.bingwahybrid.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID

class TransactionRepositoryImpl(
    private val transactionDao: TransactionDao,
) : TransactionRepository {
    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    override val transactions: StateFlow<List<Transaction>> get() = _transactions

    override suspend fun addTransaction(transaction: Transaction) {
        transactionDao.insert(transaction.toEntity())
        _transactions.value += transaction
    }

    override suspend fun getTransactions() {
        val transactions = transactionDao.getTransactions()
        _transactions.value = transactions.map { it.toDomain() }
    }

    override suspend fun getTransactionById(transactionId: UUID): Transaction {
        return transactionDao.getTransactionById(transactionId).toDomain()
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

    override suspend fun deleteTransaction(id: UUID) {
        transactionDao.deleteTransaction(id)
        _transactions.value = _transactions.value.filter { it.id != id }
    }

}