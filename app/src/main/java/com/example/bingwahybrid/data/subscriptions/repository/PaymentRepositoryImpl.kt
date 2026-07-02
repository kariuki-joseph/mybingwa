package com.example.bingwahybrid.data.subscriptions.repository

import android.util.Log
import com.example.bingwahybrid.data.mappers.toApiError
import com.example.bingwahybrid.data.remote.api.ApiService
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.features.model.Feature
import com.example.bingwahybrid.domain.features.model.FeaturePass
import com.example.bingwahybrid.domain.model.SubscriptionPackage
import com.example.bingwahybrid.domain.subscriptions.repository.PaymentRepository
import com.example.bingwahybrid.domain.settings.repository.SettingsRepository
import com.example.bingwahybrid.domain.utils.formatPhoneToTenDigits
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "PaymentRepositoryImpl"

@Singleton
class PaymentRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
    private val settingsRepository: SettingsRepository,
) : PaymentRepository {

    private var _subscriptionPackage: SubscriptionPackage? = null
    private var _selectedFeaturePass: FeaturePass? = null
    private var _selectedFeature: Feature? = null

    override fun setSubscription(subscriptionPackage: SubscriptionPackage) {
        _subscriptionPackage = subscriptionPackage
    }

    override fun getSubscription(): SubscriptionPackage? {
        return _subscriptionPackage
    }

    override suspend fun getAdminSubscriptionNumber(): String {
        try {
            val response = apiService.getSubscriptionNumbers()
            if (!response.isSuccessful) {
                val errorMessage = response.errorBody()?.toApiError()?.message
                throw Exception(errorMessage ?: "Error fetching subscription numbers")
            }

            if (response.body() == null || response.body()?.data.isNullOrEmpty()) {
                throw Exception("Empty or invalid response for subscription numbers received. Please try again.")
            }

            val activeNumber = response.body()?.data?.firstOrNull { it.isActive }
            if (activeNumber == null) {
                // fallback to local
                val cachedNumber = settingsRepository.getSetting(AppSetting.ADMIN_PAYMENT_NUMBER)
                if (cachedNumber.isNotBlank()) {
                    Log.w(TAG, "Returning cached subscription number: $cachedNumber")
                    return cachedNumber
                } else {
                    throw Exception("Seems the admin has not set the subscription number. Please contact support for further assistance")
                }
            }

            settingsRepository.saveSetting(
                AppSetting.ADMIN_PAYMENT_NUMBER,
                formatPhoneToTenDigits(activeNumber.phone)
            )
            return activeNumber.phone
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching subscription number from API: ${e.message}")
            throw e
        }
    }

    override suspend fun getAdminSiteLinkNumber(): String {
        try {
            val response = apiService.getSiteLinkNumbers()

            if (!response.isSuccessful) {
                val errorMessage = response.errorBody()?.toApiError()?.message
                throw Exception(errorMessage ?: "Error fetching site link numbers")
            }

            if (response.body() == null || response.body()?.data.isNullOrEmpty()) {
                throw Exception("No SiteLink phone number has been set by admin.")
            }

            val activeNumber = response.body()?.data?.firstOrNull { it.isActive }
            if (activeNumber == null) {
                // Fallback: Try fetching from local storage
                val cachedNumber = settingsRepository.getSetting(AppSetting.ADMIN_SITE_LINK_NUMBER)
                if (cachedNumber.isNotBlank()) {
                    Log.w(TAG, "Returning cached site link number: $cachedNumber")
                    return cachedNumber
                } else {
                    throw Exception("No active SiteLink phone number found. Please contact admin for support")
                }
            }

            settingsRepository.saveSetting(
                AppSetting.ADMIN_SITE_LINK_NUMBER,
                formatPhoneToTenDigits(activeNumber.phone)
            )

            return activeNumber.phone
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching site link number from API: ${e.message}")
            throw e
        }
    }

    override fun setSelectedFeaturePass(featurePass: FeaturePass?) {
        _selectedFeaturePass = featurePass
    }

    override fun getSelectedFeaturePass(): FeaturePass? {
        return _selectedFeaturePass
    }

    override fun setSelectedFeature(feature: Feature?) {
        _selectedFeature = feature
    }

    override fun getSelectedFeature(): Feature? {
        return _selectedFeature
    }

}
