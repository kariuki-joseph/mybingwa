package com.onebingwa.app.offers.infrastructure.adapter

import com.google.gson.Gson
import com.onebingwa.app.data.local.preferences.SecurePreferencesManager
import com.onebingwa.app.data.remote.api.ApiService
import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.worker.application.ports.outbound.WorkerCredentialPort
import com.onebingwa.app.worker.domain.GroupMemberships
import com.onebingwa.app.worker.domain.GroupResourceId
import com.onebingwa.app.worker.domain.currentNamespace
import io.mockk.every
import kotlinx.coroutines.flow.flowOf
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.UUID

class SecureOfferStoreAdapterTest {

    @Test
    fun `findByCode stays inside the requested cluster`() = runTest {
        val prefs = mockk<SecurePreferencesManager>()
        every { prefs.getString(any()) } returns null
        every { prefs.remove(any()) } just runs
        every { prefs.putString(any(), any()) } just runs
        val credentials = mockk<WorkerCredentialPort>(relaxed = true)
        every { credentials.observeMemberships() } returns flowOf(GroupMemberships.empty())
        every { credentials.currentNamespace() } returns GroupResourceId.LOCAL
        val store = SecureOfferStoreAdapter(prefs, Gson(), mockk<ApiService>(), credentials)
        val offerId = UUID.fromString("22222222-2222-4222-8222-222222222222")
        val offer = Offer.reconstitute(
            id = offerId,
            namespace = "cluster-a",
            ussdCode = "*100#",
            code = "ocr",
            version = 1,
            steps = emptyList(),
            autoRetry = false,
            numberOfRetries = 0,
        )

        store.replaceOffers("cluster-a", listOf(offer))
        store.replaceOffers(
            "cluster-b",
            listOf(offer.copy(id = UUID.randomUUID(), namespace = "cluster-b", code = "other")),
        )

        assertEquals(offerId, store.findByCodeSync("ocr", "cluster-a")?.id)
        assertNull(store.findByCodeSync("ocr", "cluster-b"))
        assertNull(store.findByCodeSync("ocr", GroupResourceId.LOCAL))
        assertNull(store.getOfferById(offerId, "cluster-b"))
    }
}
