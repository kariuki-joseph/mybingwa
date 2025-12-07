package com.example.bingwahybrid.data.offers.workers

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.bingwahybrid.data.di.WorkerEntryPoint
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import dagger.assisted.AssistedInject
import dagger.hilt.android.EntryPointAccessors
import retrofit2.HttpException

@HiltWorker
class OfferSyncWorker @AssistedInject constructor(
    context: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(context, workerParams) {
    companion object {
        private const val TAG = "OfferSyncWorker"
    }

    private val offerRepository: OfferRepository

    init {
        val entryPoint = EntryPointAccessors.fromApplication(context, WorkerEntryPoint::class.java)
        offerRepository = entryPoint.offerRepository()
    }

    override suspend fun doWork(): Result {
        return try {
            val dirtyOffers = offerRepository.getDirtyOffers()

            if (dirtyOffers.isEmpty()) {
                return Result.success()
            }

            dirtyOffers.forEach { offer ->
                try {
                    offerRepository.remoteSync(offer)
                    offerRepository.markOfferAsClean(offer.id)
                } catch (e: HttpException) {
                    Log.e(TAG, "Failed to sync offer ${offer.id}: ${e.message()}")
                } catch (e: Exception) {
                    Log.e(TAG, "Error syncing offer ${offer.id}: ${e.message}", e)
                }
            }

            Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected error: ${e.message}", e)
            Result.retry()
        }
    }
}