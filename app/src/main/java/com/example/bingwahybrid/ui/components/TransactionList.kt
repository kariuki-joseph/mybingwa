package com.example.bingwahybrid.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.bingwahybrid.data.models.TransactionDetails
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class, ExperimentalAnimationApi::class)
@Composable
fun TransactionList(transactions: List<TransactionDetails>) {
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
        items(transactions, key = { it.transactionId.toString() }) { transaction ->
            AnimatedVisibility(
                visible = true,
                enter = slideInVertically(initialOffsetY = { height -> -height }) + fadeIn() + scaleIn(),
                exit = fadeOut()
            ) {
                TransactionItem(
                    transaction = transaction,
                    modifier = Modifier
                )
            }
        }
    }
}