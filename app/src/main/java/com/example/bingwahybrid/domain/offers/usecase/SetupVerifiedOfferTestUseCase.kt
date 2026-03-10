package com.example.bingwahybrid.domain.offers.usecase

import com.example.bingwahybrid.domain.offers.enums.InputMode
import com.example.bingwahybrid.domain.offers.enums.StepType
import com.example.bingwahybrid.domain.offers.model.OfferVerificationInfo
import com.example.bingwahybrid.domain.offers.model.VerifiedOfferStep
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import com.example.bingwahybrid.domain.offers.repository.OfferVerificationRepository
import javax.inject.Inject

/**
 * Use case to set up a verified offer for testing based on the *188# USSD flow.
 * 
 * This creates verification steps based on the actual USSD screens:
 * 1. Main menu -> Select "Gift SMS" (option 8)
 * 2. Gift SMS menu -> Select "Buy Daily SMS Bundle" (option 1)
 * 3. Input phone number (0797014200)
 * 4. Select SMS bundle (option 1: 20 SMS daily at 5/-)
 * 5. Select payment option (option 1: MPESA)
 * 6. Confirm purchase (option 1: Accept)
 */
class SetupVerifiedOfferTestUseCase @Inject constructor(
    private val offerRepository: OfferRepository,
    private val offerVerificationRepository: OfferVerificationRepository
) {
    suspend fun execute(offerId: java.util.UUID? = null, phoneNumber: String = "0797014200"): Result<Unit> {
        return try {
            // Get the specified offer or first offer from repository
            val offer = if (offerId != null) {
                offerRepository.getOfferById(offerId)
                    ?: return Result.failure(Exception("Offer with ID $offerId not found"))
            } else {
                val offers = offerRepository.getAllOffers()
                offers.firstOrNull()
                    ?: return Result.failure(Exception("No offers found in repository"))
            }

            // Mark offer as verified
            val verifiedOffer = offer.copy(isVerified = true)
            offerRepository.updateOffer(verifiedOffer)

            // Create verification steps based on the USSD flow screens
            val steps = listOf(
                // Step 1: Main menu - Select "Gift SMS" (option 8)
                VerifiedOfferStep(
                    type = StepType.SELECT,
                    pattern = "Gift SMS",
                ),
                // Step 2: Gift SMS menu - Select "Buy Daily SMS Bundle" (option 1)
                VerifiedOfferStep(
                    type = StepType.SELECT,
                    pattern = "Buy Daily SMS",
                ),
                VerifiedOfferStep(
                    type = StepType.SELECT,
                    pattern = "200 SMS",
                ),
                // Step 3: Input phone number (static)
                VerifiedOfferStep(
                    type = StepType.INPUT,
                    inputMode = InputMode.STATIC,
                    inputValue = phoneNumber
                ),
                // Step 4: Select SMS bundle - "20 SMS daily at 5/-" (option 1)
                VerifiedOfferStep(
                    type = StepType.SELECT,
                    pattern = "Accept",
                ),
                // Step 5: Select payment option - "MPESA" (option 1)
                VerifiedOfferStep(
                    type = StepType.SELECT,
                    pattern = "Airtime"
                )
            )

            // Create verification info
            val verificationInfo = OfferVerificationInfo(
                offerId = offer.id,
                code = offer.ussdCode,
                version = 1,
                maxPagination = 5,
                steps = steps
            )

            // Save verification info
            offerVerificationRepository.save(verificationInfo)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
