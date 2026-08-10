package com.onebingwa.app.offers.infrastructure.adapter

import android.util.Log
import com.onebingwa.app.domain.customers.usecases.GetOrCreateCustomerUseCase
import com.onebingwa.app.domain.enums.ProcessingMode
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.domain.model.Transaction
import com.onebingwa.app.domain.settings.repository.SettingsRepository
import com.onebingwa.app.domain.transactions.engine.DialUssdUseCase
import com.onebingwa.app.domain.transactions.usecases.ObserveTransactionStatusUseCase
import com.onebingwa.app.domain.ussd.repository.OfferSession
import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.offers.domain.model.OfferVerificationInfo
import com.onebingwa.app.offers.domain.port.inbound.DryRunResult
import com.onebingwa.app.offers.domain.port.inbound.OffersPort
import com.onebingwa.app.offers.domain.port.outbound.OfferStorePort
import com.onebingwa.app.offers.domain.port.outbound.OfferVerificationPort
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OffersAdapter @Inject constructor(
    private val offerStore: OfferStorePort,
    private val offerVerification: OfferVerificationPort,
    private val settingsRepository: SettingsRepository,
    private val getOrCreateCustomerUseCase: GetOrCreateCustomerUseCase,
    private val dialUssdUseCase: DialUssdUseCase,
    private val observeTransactionStatusUseCase: ObserveTransactionStatusUseCase,
    private val offerSession: OfferSession,
) : OffersPort {

    override val myOffers: Flow<List<Offer>> = offerStore.offers

    override suspend fun getVerifiedOffers(): List<Pair<Offer, OfferVerificationInfo>> =
        offerStore.getVerifiedOffers()

    override suspend fun createVerified(offer: Offer, verification: OfferVerificationInfo) {
        val verifiedOffer = offer.copy(isVerified = true)
        offerStore.addOffer(verifiedOffer)
        offerVerification.save(verification)
    }

    override suspend fun replaceVerified(offer: Offer, verification: OfferVerificationInfo) {
        offerStore.updateOffer(offer.copy(isVerified = true))
        offerVerification.save(verification)
    }

    override suspend fun updateOffer(offer: Offer): Offer = offerStore.updateOffer(offer)

    override suspend fun deleteOffer(offer: Offer) {
        if (offer.isVerified) {
            offerVerification.deleteByOfferId(offer.id)
        }
        offerStore.deleteOffer(offer)
    }

    override suspend fun findVerificationByOfferId(offerId: UUID): OfferVerificationInfo? =
        offerVerification.findByOfferId(offerId)

    override suspend fun findExistingByCodeAndAmount(code: String, amount: Int): Offer? {
        val needle = code.trim()
        if (needle.isEmpty()) return null
        for (offer in offerStore.getAllOffers()) {
            if (!offer.isVerified || offer.price != amount) continue
            val stored = offerVerification.findByOfferId(offer.id)?.code
            if (stored.equals(needle, ignoreCase = true)) return offer
        }
        return null
    }

    override suspend fun syncSavedVerifiedOffers(offerCode: String?) {
        Log.i(
            "OffersAdapter",
            "Syncing saved verified offers (hintedOfferCode=$offerCode)",
        )
        val remoteByCode = offerStore.getVerifiedOffers()
            .associateBy { (_, verification) -> verification.code.trim().lowercase() }
        if (remoteByCode.isEmpty()) return

        for (local in offerStore.getAllOffers()) {
            if (!local.isVerified) continue
            val localVerification = offerVerification.findByOfferId(local.id) ?: continue
            val localCode = localVerification.code.trim().lowercase()
            if (localCode.isEmpty()) continue

            val remote = remoteByCode[localCode] ?: continue
            val (remoteOffer, remoteVerification) = remote

            Log.i(
                "OffersAdapter",
                "Re-syncing verified offer code=$localCode localId=${local.id} " +
                    "version ${localVerification.version}→${remoteVerification.version} " +
                    "ussd ${local.ussdCode}→${remoteOffer.ussdCode} " +
                    "(keeping name=${local.name} price=${local.price})",
            )
            replaceVerified(
                local.copy(
                    // Keep the agent-chosen sell name/price.
                    ussdCode = remoteOffer.ussdCode,
                    type = remoteOffer.type,
                    isVerified = true,
                ),
                remoteVerification.copy(offerId = local.id),
            )
        }
    }

    override suspend fun dryRun(
        templateOffer: Offer,
        verification: OfferVerificationInfo,
        phoneNumber: String,
    ): DryRunResult {
        if (settingsRepository.getProcessingMode() != ProcessingMode.ADVANCED) {
            return DryRunResult(
                success = false,
                message = "Dry run requires Advanced mode. Enable it in Settings first.",
            )
        }

        val phone = phoneNumber.trim()
        if (phone.isBlank()) {
            return DryRunResult(success = false, message = "Enter a phone number to dry run")
        }

        if (verification.steps.size < 2) {
            return DryRunResult(
                success = false,
                message = "This offer needs at least two steps to dry run (last step is skipped).",
            )
        }

        val ephemeralOffer = templateOffer.copy(
            id = UUID.randomUUID(),
            isVerified = true,
            isDirty = false,
            // Never wait for commission SMS during dry run.
            strictMode = false,
        )

        offerSession.armDryRun(verification.steps)

        val customer = getOrCreateCustomerUseCase(phone, phone)
        val transaction = Transaction(
            id = UUID.randomUUID(),
            amount = ephemeralOffer.price,
            customer = customer,
            mpesaMessage = "Unavailable: Reason - SignatureOfferDryRun",
            type = TransactionType.DRY_RUN,
            offer = ephemeralOffer,
        )

        // Observe before dialing so we never miss a fast terminal status.
        return coroutineScope {
            val statusDeferred = async(Dispatchers.IO) {
                withTimeoutOrNull(ephemeralOffer.ussdTimeoutMillis + 15_000L) {
                    observeTransactionStatusUseCase(transaction.id).first()
                }
            }

            withContext(Dispatchers.Main) {
                dialUssdUseCase(transaction)
            }

            val observed = statusDeferred.await()
            if (observed == null) {
                return@coroutineScope DryRunResult(
                    success = false,
                    message = "Dry run timed out before a USSD response was captured.",
                )
            }

            val (success, response) = observed
            val detail = response.ifBlank { "No response captured" }
            if (success) {
                DryRunResult(
                    success = true,
                    message = "All steps before the final confirm succeeded.\n\n$detail",
                )
            } else {
                DryRunResult(
                    success = false,
                    message = "Stopped at a failed step.\n\n$detail",
                )
            }
        }
    }
}
