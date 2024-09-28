package com.example.bingwahybrid.services

import com.example.bingwahybrid.data.enums.TransactionStatus
import com.example.bingwahybrid.data.models.Transaction

class TransactionService {
    fun getTransactions(): List<Transaction> {
        // Fetch transactions from a data source (e.g., network or database)
        return listOf(
            Transaction(
                id= 1,
                customerName = "John Doe",
                amount = 100,
                offerName = "1 GB for 24 Hours",
                time = "2 mins ago",
                status = TransactionStatus.PENDING
            ),
            Transaction(
                id= 2,
                customerName = "Jane Doe",
                amount = 200,
                offerName = "2 GB for 24 Hours",
                time = "5 mins ago",
                status = TransactionStatus.SUCCESS
            ),
            Transaction(
                id= 3,
                customerName = "Sam Doe",
                amount = 300,
                offerName = "3 GB for 24 Hours",
                time = "10 mins ago",
                status = TransactionStatus.FAILED
            ),
            Transaction(
                id= 4,
                customerName = "Alice Doe",
                amount = 100,
                offerName = "1 GB for 24 Hours",
                time = "1 hour ago",
                status = TransactionStatus.SUCCESS
            ),
            Transaction(
                id= 5,
                customerName = "John Doe",
                amount = 100,
                offerName = "1 GB for 24 Hours",
                time = "2 mins ago",
                status = TransactionStatus.PENDING
            ),
            Transaction(
                id= 6,
                customerName = "Jane Doe",
                amount = 200,
                offerName = "2 GB for 24 Hours",
                time = "5 mins ago",
                status = TransactionStatus.SUCCESS
            ),
            Transaction(
                id= 7,
                customerName = "Sam Doe",
                amount = 300,
                offerName = "3 GB for 24 Hours",
                time = "10 mins ago",
                status = TransactionStatus.FAILED
            ),
            Transaction(
                id= 8,
                customerName = "Alice Doe",
                amount = 100,
                offerName = "1 GB for 24 Hours",
                time = "1 hour ago",
                status = TransactionStatus.SUCCESS
            ),
            Transaction(
                id= 9,
                customerName = "John Doe",
                amount = 100,
                offerName = "1 GB for 24 Hours",
                time = "2 mins ago",
                status = TransactionStatus.PENDING
            ),
            Transaction(
                id= 10,
                customerName = "Jane Doe",
                amount = 200,
                offerName = "2 GB for 24 Hours",
                time = "5 mins ago",
                status = TransactionStatus.SUCCESS
            ),
            Transaction(
                id= 11,
                customerName = "Sam Doe",
                amount = 300,
                offerName = "3 GB for 24 Hours",
                time = "10 mins ago",
                status = TransactionStatus.FAILED
            ),
            Transaction(
                id= 12,
                customerName = "Alice Doe",
                amount = 100,
                offerName = "1 GB for 24 Hours",
                time = "1 hour ago",
                status = TransactionStatus.SUCCESS
            ),

        )
    }
}