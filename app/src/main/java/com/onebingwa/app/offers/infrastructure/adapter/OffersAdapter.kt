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
import com.onebingwa.app.worker.domain.GroupResourceId
import com.onebingwa.app.worker.domain.WorkerCredentialPort
import com.onebingwa.app.worker.domain.currentNamespace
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
    private val workerCredentials: WorkerCredentialPort,
) : OffersPort {

    override val myOffers: Flow<List<Offer>> = offerStore.offers

    override suspend fun getSignatureOffers(): List<Pair<Offer, OfferVerificationInfo>> =
        offerStore.getSignatureOffers()

    override suspend fun getOffers(namespace: String?): List<Pair<Offer, OfferVerificationInfo>> {
        val scoped = namespaceOf(namespace)
        return offerStore.getAllOffers(scoped).map { offer ->
            val verification = offerVerification.findByOfferId(offer.id, offer.namespace)
                ?: OfferVerificationInfo(
                    offerId = offer.id,
                    code = "",
                    version = 0,
                    steps = emptyList(),
                    namespace = offer.namespace,
                )
            offer to verification
        }
    }

    override suspend fun getOffer(id: UUID, namespace: String?): Offer? =
        offerStore.getOffer(namespaceOf(namespace), id)

    override suspend fun createVerified(offer: Offer, verification: OfferVerificationInfo) {
        val namespaced = bindNamespace(offer)
        offerStore.addOffer(namespaced.copy(isVerified = true))
        offerVerification.save(verification.copy(offerId = namespaced.id, namespace = namespaced.namespace))
    }

    override suspend fun replaceVerified(offer: Offer, verification: OfferVerificationInfo) {
        val namespaced = bindNamespace(offer)
        offerStore.updateOffer(namespaced.copy(isVerified = true))
        offerVerification.save(verification.copy(offerId = namespaced.id, namespace = namespaced.namespace))
    }

    override suspend fun updateOffer(offer: Offer): Offer = offerStore.updateOffer(bindNamespace(offer))

    override suspend fun deleteOffer(offer: Offer) {
        if (offer.isVerified) {
            offerVerification.deleteByOfferId(offer.id, offer.namespace)
        }
        offerStore.deleteOffer(offer)
    }

    override suspend fun clearLocalClusterOffers() {
        val namespace = workerCredentials.currentNamespace()
        offerStore.deleteOffersByNamespace(namespace)
        offerVerification.deleteByNamespace(namespace)
    }

    override suspend fun clearOffersByIds(offerIds: Collection<String>) {
        for (raw in offerIds) {
            val key = GroupResourceId.parse(raw) ?: continue
            if (key.namespaced) {
                offerVerification.deleteByOfferId(key.offerId, key.namespace)
                offerStore.deleteOffer(key.namespace, key.offerId)
            } else {
                offerVerification.deleteByOfferId(key.offerId)
                offerStore.deleteOfferById(key.offerId)
            }
        }
    }

    override suspend fun clearOffersByNamespace(namespace: String) {
        if (namespace.isBlank()) return
        offerVerification.deleteByNamespace(namespace)
        offerStore.deleteOffersByNamespace(namespace)
    }

    override suspend fun findLocalById(offerId: String): Offer? {
        val key = GroupResourceId.parse(offerId) ?: return null
        return if (key.namespaced) {
            offerStore.getOffer(key.namespace, key.offerId)
        } else {
            offerStore.getOfferById(key.offerId)
        }
    }

    override suspend fun findVerificationByOfferId(
        offerId: UUID,
        namespace: String?,
    ): OfferVerificationInfo? =
        offerVerification.findByOfferId(offerId, namespaceOf(namespace))

    override suspend fun findExistingByCodeAndAmount(code: String, amount: Int): Offer? {
        val needle = code.trim()
        if (needle.isEmpty()) return null
        for (offer in offerStore.getAllOffers()) {
            if (!offer.isVerified || offer.price != amount) continue
            val stored = offerVerification.findByOfferId(offer.id, offer.namespace)?.code
            if (stored.equals(needle, ignoreCase = true)) return offer
        }
        return null
    }

    override suspend fun syncSavedOffers(offerCode: String?, namespace: String?) {
        val scoped = namespaceOf(namespace)
        Log.i(
            "OffersAdapter",
            "Syncing saved offers (hintedOfferCode=$offerCode namespace=$scoped)",
        )
        val membership = workerCredentials.getMembership(scoped)
        val targetIds = membership?.offerIds?.takeIf { it.isNotEmpty() }
        if (scoped.isNotBlank() && !workerCredentials.beginSync(scoped)) {
            return
        }
        try {
            val remoteByCode = offerStore.getSignatureOffers()
                .associateBy { (_, verification) -> verification.code.trim().lowercase() }
            if (remoteByCode.isEmpty()) return

            for (local in offerStore.getAllOffers(scoped)) {
                val encoded = GroupResourceId.encode(local.namespace, local.id)
                if (targetIds != null &&
                    encoded !in targetIds &&
                    local.id.toString() !in targetIds
                ) {
                    continue
                }
                if (!local.isVerified) continue
                val localVerification = offerVerification.findByOfferId(local.id, local.namespace)
                    ?: continue
                val localCode = localVerification.code.trim().lowercase()
                if (localCode.isEmpty()) continue

                val remote = remoteByCode[localCode] ?: continue
                val (remoteOffer, remoteVerification) = remote

                Log.i(
                    "OffersAdapter",
                    "Re-syncing offer code=$localCode localId=${local.id} " +
                        "version ${localVerification.version}→${remoteVerification.version} " +
                        "ussd ${local.ussdCode}→${remoteOffer.ussdCode} " +
                        "(keeping name=${local.name} price=${local.price})",
                )
                replaceVerified(
                    local.copy(
                        ussdCode = remoteOffer.ussdCode,
                        type = remoteOffer.type,
                        isVerified = true,
                    ),
                    remoteVerification.copy(offerId = local.id, namespace = local.namespace),
                )
            }
            if (scoped.isNotBlank()) {
                workerCredentials.endSync(scoped, cursor = offerCode)
            }
        } catch (error: Exception) {
            if (scoped.isNotBlank()) {
                workerCredentials.endSync(scoped, error = error.message)
            }
            throw error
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

    private fun namespaceOf(explicit: String?): String =
        explicit?.takeIf { it.isNotBlank() } ?: workerCredentials.currentNamespace()

    private fun bindNamespace(offer: Offer): Offer {
        if (offer.namespace.isNotBlank()) return offer
        return offer.copy(namespace = workerCredentials.currentNamespace())
    }
}
