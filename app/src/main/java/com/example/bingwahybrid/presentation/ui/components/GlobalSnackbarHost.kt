package com.example.bingwahybrid.presentation.ui.components

import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.example.bingwahybrid.domain.utils.SnackbarManager

@Composable
fun GlobalSnackbarHost() {
    val snackbarHostState = remember { SnackbarHostState() }
    SnackbarManager.init(snackbarHostState)
    SnackbarHost(hostState = snackbarHostState)
}