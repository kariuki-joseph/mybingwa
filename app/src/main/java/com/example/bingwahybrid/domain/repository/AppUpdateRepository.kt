package com.example.bingwahybrid.domain.repository

import com.example.bingwahybrid.domain.updates.enums.UpdateState
import kotlinx.coroutines.flow.StateFlow

interface AppUpdateRepository {
    val updateState: StateFlow<UpdateState>
    suspend fun checkForUpdates()
    fun downloadAndInstall(apkUrl: String)
    fun hideInstallDialog(time: Long)
}