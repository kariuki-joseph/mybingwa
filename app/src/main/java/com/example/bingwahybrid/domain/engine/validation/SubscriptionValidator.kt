package com.example.bingwahybrid.domain.engine.validation

import com.example.bingwahybrid.domain.engine.validation.enums.ValidationResult
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.enums.TransactionType
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.features.enums.FeatureCodes
import com.example.bingwahybrid.domain.features.repository.FeatureRepository
import com.example.bingwahybrid.domain.offers.repository.OfferVerificationRepository
import com.example.bingwahybrid.domain.subscriptions.repository.SubscriptionRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SubscriptionValidator @Inject constructor(
    private val subscriptionRepository: SubscriptionRepository,
    private val offerVerificationRepository: OfferVerificationRepository,
    private val featureRepository: FeatureRepository
) : TransactionValidator {
    private val excludedTypes =
        setOf(TransactionType.SUBSCRIPTION_RENEWAL, TransactionType.AIRTIME_BALANCE_CHECK)
    private val featureCode = FeatureCodes.SUBSCRIPTION_BINGWAHYBRID

    override suspend fun validate(transaction: Transaction): ValidationResult {
        if (transaction.type in excludedTypes) return ValidationResult.Success

        if (!subscriptionRepository.hasSubscriptionForFeature(featureCode)) {
            return ValidationResult.Failure(
                TransactionStatus.FAILED,
                "Failed. You have no active subscription. Please subscribe then retry."
            )
        }

        transaction.offer?.takeIf { it.isVerified }?.let { offer ->
            offerVerificationRepository.findByOfferId(offer.id)?.let { verificationInfo ->
                featureRepository.getFeatureByCode(verificationInfo.code)?.let { feature ->
                    if (feature.requiresPurchase && !subscriptionRepository.hasSubscriptionForFeature(
                            verificationInfo.code
                        )
                    ) {
                        return ValidationResult.Failure(
                            TransactionStatus.FAILED,
                            "Failed. You have no active subscription for this offer. Please subscribe to continue"
                        )
                    }
                }
            }
        }

        return ValidationResult.Success
    }
}