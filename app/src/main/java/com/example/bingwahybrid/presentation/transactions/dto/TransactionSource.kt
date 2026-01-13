package com.example.bingwahybrid.presentation.transactions.dto

import androidx.paging.compose.LazyPagingItems
import com.example.bingwahybrid.domain.model.Transaction

sealed class TransactionSource {
    data class ListSource(val items: List<Transaction>) : TransactionSource()
    data class PagingSource(val items: LazyPagingItems<Transaction>) : TransactionSource()
}