package com.example.bingwahybrid.domain.workers

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.bingwahybrid.data.di.WorkerEntryPoint
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.repository.CustomerRepository
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.usecase.customer.SaveContactUseCase
import com.example.bingwahybrid.domain.usecase.customer.exceptions.CustomerAlreadySavedInPhoneBookException
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val TAG = "SaveContactsWorker"

class SaveContactsWorker(
    context: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(context, workerParams) {

    private val customerRepository: CustomerRepository
    private val saveContactUseCase: SaveContactUseCase
    private val settingsRepository: SettingsRepository

    init {
        val entryPoint = EntryPointAccessors.fromApplication(context, WorkerEntryPoint::class.java)
        customerRepository = entryPoint.customerRepository()
        saveContactUseCase = entryPoint.saveContactUseCase()
        settingsRepository = entryPoint.settingsRepository()
    }

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        if (!settingsRepository.getSetting(AppSetting.AUTO_SAVE_CONTACTS).toBoolean()) {
            return@withContext Result.success()
        }

        val phone = inputData.getString("phone") ?: return@withContext Result.failure()
        try {
            val customer = customerRepository.getCustomerByPhone(phone)

            // Skip saving customers without a name
            if (customer.name == customer.phone) {
                return@withContext Result.success()
            }

            val parts = customer.name.split(" ")

            val firstName = parts.firstOrNull() ?: ""
            val lastName = if (parts.size > 1) parts.last() else ""
            val finalName = "$firstName $lastName Bingwa".trim()

            val saved = saveContactUseCase(phone, finalName)
            if (saved) {
                customerRepository.markCustomerAsSavedInContacts(phone)
            } else {
                Log.d(TAG, "Unable to save customer ")
            }

            Result.success()

        } catch (e: CustomerAlreadySavedInPhoneBookException) {
            customerRepository.markCustomerAsSavedInContacts(phone)
            Result.success()
        } catch (e: SecurityException) {
            Log.e(TAG, "Permission denied: ${e.message}")
            Result.failure()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to save contact: ${e.message}", e)
            Result.retry()
        }
    }
}
