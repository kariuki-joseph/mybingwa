package com.onebingwa.app.updates.domain.repository

import com.onebingwa.app.updates.domain.enums.UpdateState
import kotlinx.coroutines.flow.StateFlow

interface AppUpdateRepository {
    val updateState: StateFlow<UpdateState>
    suspend fun checkForUpdates()
    fun downloadAndInstall(apkUrl: String)
    fun hideInstallDialog(time: Long)
}