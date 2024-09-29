// TransactionList.kt
package com.example.bingwahybrid.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.bingwahybrid.data.models.TransactionWithDetails

@Composable
fun TransactionList(transactions: List<TransactionWithDetails>) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(transactions) { transaction ->
            TransactionItem(transaction)
        }
    }
}