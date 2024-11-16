package com.example.bingwahybrid.presentation.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.presentation.dto.TransactionDTO

@Composable
fun TransactionList(
    transactions: List<Transaction>,
    onTransactionClick: (Transaction) -> Unit = {},
) {
    val listState = rememberLazyListState()

    // Optional: delay scrolling for a smoother experience
    LaunchedEffect(transactions.size) {
        if (transactions.isNotEmpty()) {
            listState.animateScrollToItem(transactions.size - 1)
        }
    }

    LazyColumn(
        state = listState,
        reverseLayout = true, // Scrolls from bottom to top
        verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(transactions, key = { it.id.toString() }) { transaction ->
            AnimatedVisibility(
                visible = true,
                enter = slideInVertically(initialOffsetY = { height -> -height }) + fadeIn() + scaleIn(),
                exit = fadeOut()
            ) {
                TransactionItem(
                    transaction = transaction,
                    modifier = Modifier,
                    onClick = { onTransactionClick(transaction) }
                )
            }
        }
    }
}