package com.example.bingwahybrid.data.offers.workers

import android.content.Context
import android.util.Log
import androidx.compose.runtime.ReusableComposition
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.bingwahybrid.data.di.WorkerEntryPoint
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import dagger.assisted.AssistedInject
import dagger.hilt.android.EntryPointAccessors
import retrofit2.HttpException
import java.util.UUID

@HiltWorker
class DeleteOfferWorker @AssistedInject constructor(
    context: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(context, workerParams) {
    companion object {
        const val OFFER_ID = "offer_id"
        private const val TAG = "DeleteOfferWorker"
    }

    private val offerRepository: OfferRepository

    init {
        val entryPoint = EntryPointAccessors.fromApplication(context, WorkerEntryPoint::class.java)
        offerRepository = entryPoint.offerRepository()
    }

    override suspend fun doWork(): Result {
        return try {
            val offerIdString = inputData.getString(OFFER_ID) ?: return Result.failure()
            val offerId = UUID.fromString(offerIdString)

            offerRepository.deleteRemoteOffer(offerId)
            Result.success()
        } catch (e: HttpException) {
            if (e.code() == 404) {
                return Result.success()
            }

            Result.retry()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}

