package com.onebingwa.app.domain.engine.validation

import com.onebingwa.app.domain.engine.validation.enums.ValidationResult
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.domain.featureflags.FeatureFlags
import com.onebingwa.app.domain.features.repository.FeatureRepository
import com.onebingwa.app.domain.model.Transaction
import com.onebingwa.app.domain.features.enums.FeatureCodes
import com.onebingwa.app.domain.offers.repository.OfferVerificationRepository
import com.onebingwa.app.domain.subscriptions.repository.SubscriptionRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SubscriptionValidator @Inject constructor(
    private val subscriptionRepository: SubscriptionRepository,
    private val offerVerificationRepository: OfferVerificationRepository,
    private val featureRepository: FeatureRepository,
    private val featureFlags: FeatureFlags
) : TransactionValidator {
    private val excludedTypes =
        setOf(TransactionType.SUBSCRIPTION_RENEWAL, TransactionType.AIRTIME_BALANCE_CHECK)

    override suspend fun validate(transaction: Transaction): ValidationResult {
        return ValidationResult.Success
        if (transaction.type in excludedTypes) return ValidationResult.Success
        if (featureFlags.isSubscriptionFreePassEnabled.first()) return ValidationResult.Success

        if (!subscriptionRepository.hasSubscriptionForFeature(FeatureCodes.SUBSCRIPTION_ONEBINGWA)) {
            return ValidationResult.Failure(
                TransactionStatus.FAILED,
                "Failed. You have no active subscription. Please subscribe then retry."
            )
        }

        val verifiedOffer = transaction.offer?.takeIf { it.isVerified }

        if (verifiedOffer != null && subscriptionRepository.hasSubscriptionForFeature(FeatureCodes.SUBSCRIPTION_HAKIKISHA_OFFERS)) {
            return ValidationResult.Success
        }

        val hasVerifiedOfferAccess = verifiedOffer?.let { offer ->
            offerVerificationRepository.findByOfferId(offer.id)?.code?.takeIf { code ->
                featureRepository.getFeatureByCode(code)?.requiresPurchase == true
            }?.let { code -> subscriptionRepository.hasSubscriptionForFeature(code) } ?: false
        } ?: true

        if (!hasVerifiedOfferAccess) {
            return ValidationResult.Failure(
                TransactionStatus.FAILED,
                "Failed. You have no active subscription for hakikisha offers. Please subscribe then try again."
            )
        }

        return ValidationResult.Success
    }
}