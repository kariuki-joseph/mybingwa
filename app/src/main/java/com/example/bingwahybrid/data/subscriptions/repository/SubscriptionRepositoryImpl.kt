package com.example.bingwahybrid.data.subscriptions.repository

import android.os.Build
import android.util.Log
import com.example.bingwahybrid.data.local.dao.SubscriptionPlanDao
import com.example.bingwahybrid.data.local.preferences.EncryptedPreferencesManager
import com.example.bingwahybrid.data.mappers.toApiError
import com.example.bingwahybrid.data.remote.api.ApiService
import com.example.bingwahybrid.data.remote.api.request.RedeemCouponRequest
import com.example.bingwahybrid.data.subscriptions.requests.SignExistingSubscriptionRequest
import com.example.bingwahybrid.data.subscriptions.requests.SubscriptionRequest
import com.example.bingwahybrid.data.remote.api.response.RedeemCouponResult
import com.example.bingwahybrid.data.subscriptions.response.SignedSubscriptionResponse
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.enums.SubscriptionType
import com.example.bingwahybrid.domain.features.model.Feature
import com.example.bingwahybrid.domain.security.PublicKeyProvider
import com.example.bingwahybrid.domain.features.model.FeaturePass
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.security.DeviceIdProvider
import com.example.bingwahybrid.domain.security.SignatureVerifier
import com.example.bingwahybrid.domain.subscriptions.model.SignedSubscription
import com.example.bingwahybrid.domain.subscriptions.model.Subscription
import com.example.bingwahybrid.domain.subscriptions.model.isExpired
import com.example.bingwahybrid.domain.subscriptions.repository.SubscriptionRepository
import com.example.bingwahybrid.domain.utils.Constants
import com.example.bingwahybrid.domain.utils.DeviceUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

private const val SUBSCRIPTIONS_KEY = "encrypted_subscriptions"
private const val TAG = "SharedPrefsSubscriptionRepository"

class SubscriptionRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
    private val settingsRepository: SettingsRepository,
    private val encryptedPrefsManager: EncryptedPreferencesManager,
    private val jsonSerializer: SubscriptionJsonSerializer,
    private val signatureVerifier: SignatureVerifier,
    private val deviceIdProvider: DeviceIdProvider,
    private val publicKeyProvider: PublicKeyProvider,
    private val subscriptionPlanDao: SubscriptionPlanDao,
) : SubscriptionRepository {

    private val _subscriptionsStateFlow =
        MutableStateFlow<Map<String, SignedSubscription>>(emptyMap())

    init {
        loadSubscriptionsFromEncryptedPrefs()
    }

    override val activePlansFlow: Flow<List<Subscription>> = _subscriptionsStateFlow
        .asStateFlow()
        .map { signedSubscriptionsMap ->
            signedSubscriptionsMap.values
                .filter { hasValidSignature(it) }
                .filter { hasValidDeviceId(it) }
                .filter { !it.data.isExpired() }
                .map { signedSubscription ->
                    signedSubscription.data
                }
        }

    private fun loadSubscriptionsFromEncryptedPrefs() {
        try {
            cleanupExpiredSubscriptions()
            val json = encryptedPrefsManager.getString(SUBSCRIPTIONS_KEY)
            val subscriptions = jsonSerializer.deserialize(json)
            _subscriptionsStateFlow.value = subscriptions
        } catch (e: Exception) {
            _subscriptionsStateFlow.value = emptyMap()
        }
    }

    private fun saveSubscriptionsToEncryptedPrefs(subscriptions: Map<String, SignedSubscription>) {
        try {
            val json = jsonSerializer.serialize(subscriptions)
            encryptedPrefsManager.putString(SUBSCRIPTIONS_KEY, json)
            _subscriptionsStateFlow.value = subscriptions
        } catch (e: Exception) {
            throw Exception("Failed to save subscriptions: ${e.message}", e)
        }
    }

    private fun getSubscriptionByFeatureCode(
        featureCode: String,
        type: SubscriptionType? = null
    ): SignedSubscription? {
        val subscriptions = _subscriptionsStateFlow.value

        val subscription = if (type != null) {
            subscriptions[createCompositeKey(featureCode, type)]
        } else {
            val unlimitedKey = createCompositeKey(featureCode, SubscriptionType.UNLIMITED)
            val limitedKey = createCompositeKey(featureCode, SubscriptionType.LIMITED)
            subscriptions[unlimitedKey] ?: subscriptions[limitedKey]
        }

        return subscription?.takeIf { hasValidSignature(it) && hasValidDeviceId(it) }
    }

    private fun hasValidSignature(signedSubscription: SignedSubscription): Boolean {
        val signature = signedSubscription.signature
        if (signature.isNullOrEmpty()) {
            return false
        }

        if (signedSubscription.data.type == SubscriptionType.LIMITED) {
            val currentDeviceId = deviceIdProvider.getDeviceId()
            return signedSubscription.data.deviceId == currentDeviceId
        }

        return try {
            val publicKeyBytes = publicKeyProvider.getServerPublicKey() ?: return false

            signatureVerifier.verify(
                signedSubscription.data,
                signature,
                publicKeyBytes
            )
        } catch (e: Exception) {
            false
        }
    }

    private fun hasValidDeviceId(signedSubscription: SignedSubscription): Boolean {
        val currentDeviceId = deviceIdProvider.getDeviceId()
        return signedSubscription.data.deviceId == currentDeviceId
    }

    private fun cleanupExpiredSubscriptions() {
        try {
            val currentSubscriptions = _subscriptionsStateFlow.value.toMutableMap()
            val invalidSignatureKeys = currentSubscriptions.entries
                .filterNot { hasValidSignature(it.value) }
                .map { it.key }
            val invalidDeviceKeys = currentSubscriptions.entries
                .filterNot { hasValidDeviceId(it.value) }
                .map { it.key }
            val expiredKeys = currentSubscriptions.entries
                .filter { it.value.data.isExpired() }
                .map { it.key }

            val keysToRemove = (invalidSignatureKeys + invalidDeviceKeys + expiredKeys).toSet()

            keysToRemove.forEach { key ->
                currentSubscriptions.remove(key)
            }

            if (keysToRemove.isNotEmpty()) {
                saveSubscriptionsToEncryptedPrefs(currentSubscriptions)
            }
        } catch (e: Exception) {
        }
    }

    override suspend fun clearSubscriptions() {
        try {
            encryptedPrefsManager.remove(SUBSCRIPTIONS_KEY)
            _subscriptionsStateFlow.value = emptyMap()
        } catch (e: Exception) {
            throw e
        }
    }

    override suspend fun subscribe(feature: Feature, pass: FeaturePass): Subscription {
        try {
            val currentSubscription = getSubscriptionByFeatureCode(feature.code, pass.type)
            val currentLimit = currentSubscription?.data?.limit ?: 0L

            val deviceId = deviceIdProvider.getDeviceId()
            val connectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)
            val appVersion = Constants.APP_VERSION
            val osVersion = Build.VERSION.RELEASE
            val deviceModel = DeviceUtils.getDeviceModel()

            val subscriptionRequest = SubscriptionRequest(
                featurePassId = pass.id,
                currentLimit = currentLimit,
                deviceId = deviceId,
                connectId = connectId,
                appVersion = appVersion,
                osVersion = osVersion,
                deviceModel = deviceModel
            )

            val response = apiService.requestNewSubscription(subscriptionRequest)

            if (!response.isSuccessful) {
                val errorMessage = response.errorBody()?.toApiError()?.message
                throw Exception(errorMessage ?: "Error renewing your subscription")
            }

            val signedResponse: SignedSubscriptionResponse = response.body()
                ?: throw Exception("Received empty response while renewing your subscription")

            if (!signedResponse.success) {
                throw Exception(signedResponse.message)
            }

            val subscription = validateAndSaveSignedSubscription(signedResponse)
            return subscription

        } catch (e: Exception) {
            throw e
        }
    }

    override suspend fun getActiveSubscriptions(): List<Subscription> {
        cleanupExpiredSubscriptions()
        val allSubscriptions = _subscriptionsStateFlow.value.values
        val validSubscriptions = allSubscriptions
            .filter { hasValidSignature(it) }
            .filter { hasValidDeviceId(it) }
            .filter { !it.data.isExpired() }
        return validSubscriptions.map { it.data }
    }

    override suspend fun redeemCoupon(couponCode: String, featureCode: String): RedeemCouponResult {
        try {
            val request = RedeemCouponRequest(couponCode, featureCode)
            val response = apiService.redeemCoupon(request)
            if (!response.isSuccessful) {
                val errorMessage = response.errorBody()?.toApiError()?.message
                throw Exception(errorMessage ?: "Error redeeming coupon")
            }

            val result =
                response.body()?.data ?: throw Exception("Empty response from redeem coupon API")

            if (result.durationHours > 0) {
                val incrementMillis = (result.durationHours * 60 * 60 * 1000).toLong()

                val currentSubscriptions = _subscriptionsStateFlow.value.toMutableMap()
                val compositeKey = createCompositeKey(featureCode, SubscriptionType.UNLIMITED)
                val existingSignedSubscription = currentSubscriptions[compositeKey]

                val newLimit = if (existingSignedSubscription != null) {
                    if (!hasValidSignature(existingSignedSubscription)) {
                        throw Exception("Invalid subscription signature. Possible tampering detected.")
                    }
                    val currentSubscription = existingSignedSubscription.data
                    currentSubscription.limit + incrementMillis
                } else {
                    val currentTime = System.currentTimeMillis()
                    currentTime + incrementMillis
                }

                // Always sign the subscription afresh via API after coupon redemption
                signAndSaveUnlimitedSubscription(newLimit)
            }

            return result
        } catch (e: Exception) {
            throw e
        }
    }

    override suspend fun decrementTokens(featureCode: String, count: Int) {
        try {
            val currentSubscriptions = _subscriptionsStateFlow.value.toMutableMap()
            val compositeKey = createCompositeKey(featureCode, SubscriptionType.LIMITED)
            val existingSignedSubscription = currentSubscriptions[compositeKey]

            if (existingSignedSubscription != null) {
                if (!hasValidSignature(existingSignedSubscription)) {
                    throw Exception("Invalid subscription signature. Subscription may have been tampered with.")
                }

                val currentSubscription = existingSignedSubscription.data
                val newLimit = (currentSubscription.limit - count).coerceAtLeast(0L)

                val updatedSubscription = currentSubscription.copy(limit = newLimit)
                val updatedSignedSubscription =
                    existingSignedSubscription.copy(data = updatedSubscription)

                currentSubscriptions[compositeKey] = updatedSignedSubscription
                saveSubscriptionsToEncryptedPrefs(currentSubscriptions)
            }
        } catch (e: Exception) {
            throw e
        }
    }

    override suspend fun hasSubscriptionForFeature(featureCode: String): Boolean {
        val allSubscriptions = _subscriptionsStateFlow.value.values
            .filter { it.data.featureCode == featureCode }
            .filter { hasValidSignature(it) }
            .filter { hasValidDeviceId(it) }
            .filter { !it.data.isExpired() }

        val unlimited = allSubscriptions.firstOrNull { it.data.type == SubscriptionType.UNLIMITED }
        val limited = allSubscriptions.firstOrNull { it.data.type == SubscriptionType.LIMITED }

        return unlimited != null || (limited != null && limited.data.limit > 0)
    }

    override suspend fun migrateExistingSubscription(type: SubscriptionType) {
        try {
            val subscriptionEntity = subscriptionPlanDao.getByType(type.name)
            if (subscriptionEntity == null) {
                return
            }

            val deviceId = deviceIdProvider.getDeviceId()
            val request = SignExistingSubscriptionRequest(
                type = type,
                currentLimit = subscriptionEntity.limit,
                deviceId = deviceId
            )

            val response = apiService.signExistingSubscription(request)

            if (!response.isSuccessful) {
                val errorMessage = response.errorBody()?.toApiError()?.message
                throw Exception(errorMessage ?: "Error signing existing subscription")
            }

            val signedResponse: SignedSubscriptionResponse = response.body()
                ?: throw Exception("Received empty response while signing subscription")

            if (!signedResponse.success) {
                throw Exception(signedResponse.message)
            }

            val subscription = validateAndSaveSignedSubscription(signedResponse)
            Log.d(
                TAG,
                "Migrated subscription: ${
                    SignedSubscription(
                        data = subscription,
                        signature = signedResponse.signature
                    )
                }"
            )
            Log.d(TAG, "Current subscriptions after migration: ${_subscriptionsStateFlow.value}")

            // Delete from Room database after successful migration
            subscriptionPlanDao.deletePlan(subscriptionEntity)
        } catch (e: Exception) {
            throw e
        }
    }

    private suspend fun signAndSaveUnlimitedSubscription(
        limit: Long,
    ) {
        try {
            val deviceId = deviceIdProvider.getDeviceId()

            val request = SignExistingSubscriptionRequest(
                type = SubscriptionType.UNLIMITED,
                currentLimit = limit,
                deviceId = deviceId
            )

            val response = apiService.signExistingSubscription(request)

            if (!response.isSuccessful) {
                val errorMessage = response.errorBody()?.toApiError()?.message
                throw Exception(errorMessage ?: "Error signing subscription")
            }

            val signedResponse: SignedSubscriptionResponse = response.body()
                ?: throw Exception("Received empty response while signing subscription")

            if (!signedResponse.success) {
                throw Exception(signedResponse.message)
            }

            validateAndSaveSignedSubscription(signedResponse)
        } catch (e: Exception) {
            throw e
        }
    }

    private fun validateAndSaveSignedSubscription(
        signedResponse: SignedSubscriptionResponse
    ): Subscription {
        val subscriptionData = signedResponse.data
        val signature = signedResponse.signature

        val subscription = Subscription(
            featureCode = subscriptionData.featureCode,
            type = subscriptionData.type,
            limit = subscriptionData.limit,
            deviceId = subscriptionData.deviceId
        )

        val signedSubscription = SignedSubscription(
            data = subscription,
            signature = signature
        )

        if (!hasValidSignature(signedSubscription)) {
            throw Exception("Invalid subscription signature. Please update your app or contact support.")
        }

        val currentSubscriptions = _subscriptionsStateFlow.value.toMutableMap()
        val compositeKey = createCompositeKey(subscription.featureCode, subscription.type)
        currentSubscriptions[compositeKey] = signedSubscription

        saveSubscriptionsToEncryptedPrefs(currentSubscriptions)

        return subscription
    }

    private fun createCompositeKey(featureCode: String, type: SubscriptionType): String {
        return "$featureCode:${type.name}"
    }
}

