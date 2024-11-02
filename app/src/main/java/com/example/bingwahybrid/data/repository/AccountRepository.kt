package com.example.bingwahybrid.data.repository

import kotlinx.coroutines.flow.StateFlow

interface AccountRepository {
    val airtimeBalance: StateFlow<Int>
    suspend fun updateAirtimeBalance()
    suspend fun activateAccount()
    suspend fun isAccountActive(): Boolean
    suspend fun suspendAccount()
    suspend fun isAccountSuspended(): Boolean
}