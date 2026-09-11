package com.onebingwa.app.contacts.infrastructure.workers

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ListenableWorker.Result as WorkerResult
import androidx.work.WorkerParameters
import com.onebingwa.app.data.di.WorkerEntryPoint
import com.onebingwa.app.contacts.domain.PhonebookSyncMode
import com.onebingwa.app.domain.enums.AppSetting
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PhonebookDailySyncWorker(
    context: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): WorkerResult = withContext(Dispatchers.IO) {
        val entryPoint =
            EntryPointAccessors.fromApplication(applicationContext, WorkerEntryPoint::class.java)
        val settingsRepository = entryPoint.settingsRepository()
        val syncUseCase = entryPoint.syncPhonebookContactsUseCase()

        val enabled = settingsRepository.getSetting(AppSetting.AUTO_SAVE_CONTACTS) == "true"
        if (!enabled) return@withContext WorkerResult.success()

        val granted = ContextCompat.checkSelfPermission(
            applicationContext,
            Manifest.permission.READ_CONTACTS,
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) return@withContext WorkerResult.success()

        if (syncUseCase(PhonebookSyncMode.Full).isFailure) return@withContext WorkerResult.retry()
        WorkerResult.success()
    }
}
