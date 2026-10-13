package com.onebingwa.app.centrifugo.infrastructure.adapter

import com.google.gson.Gson
import com.onebingwa.app.offers.application.ports.outbound.OfferStorePort
import com.onebingwa.app.offers.infrastructure.mapper.toDomain
import com.onebingwa.app.testutil.fixtures.OfferFixtures
import com.onebingwa.app.transactions.domain.usecases.CreateTransactionUseCase
import com.onebingwa.app.transactions.engine.DialUssdUseCase
import com.onebingwa.app.worker.infrastructure.dto.ClusterOfferDto
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class OfferRunAdapterTest {

    private val offerStore = mockk<OfferStorePort>()
    private val createTransaction = mockk<CreateTransactionUseCase>(relaxed = true)
    private val dialUssd = mockk<DialUssdUseCase>(relaxed = true)
    private val adapter = OfferRunAdapter(offerStore, createTransaction, dialUssd)

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `looks up offer by code and cluster namespace`() = runTest {
        val clusterId = "9f4dc4a5-d0a4-4cbc-90f7-4064690d6fd5"
        val offer = OfferFixtures.create(
            id = UUID.fromString("11111111-1111-4111-8111-111111111111"),
            code = "sms_gitft_11",
            namespace = clusterId,
        )
        coEvery { offerStore.findByCode("sms_gitft_11", clusterId) } returns offer

        try {
            adapter.run(
                offerCode = "sms_gitft_11",
                phoneNumbers = emptyList(),
                amount = 20,
                namespace = clusterId,
            )
        } catch (e: Exception) {
            assertEquals("No phone numbers provided", e.message)
            return@runTest
        }
        error("expected empty phone numbers to fail after lookup")
    }

    @Test
    fun `throws when offer is missing from the cluster namespace`() = runTest {
        val clusterId = "9f4dc4a5-d0a4-4cbc-90f7-4064690d6fd5"
        coEvery { offerStore.findByCode("sms_gitft_11", clusterId) } returns null

        try {
            adapter.run(
                offerCode = "sms_gitft_11",
                phoneNumbers = listOf("0712345678"),
                amount = 20,
                namespace = clusterId,
            )
            error("expected missing offer")
        } catch (e: Exception) {
            assertTrue(
                e.message?.contains("No offer found for code \"sms_gitft_11\" in namespace \"$clusterId\"") == true,
            )
        }
    }

    @Test
    fun `finds a synced worker offer by code in the cluster namespace`() = runTest {
        val clusterId = "9f4dc4a5-d0a4-4cbc-90f7-4064690d6fd5"
        val json = """
            {
              "id": "11111111-1111-4111-8111-111111111111",
              "ussd_code": "*544#",
              "code": "sms_gitft_11",
              "steps": []
            }
        """.trimIndent()
        val synced = Gson().fromJson(json, ClusterOfferDto::class.java).toDomain(clusterId)
        val stored = mutableListOf(synced)
        val store = mockk<OfferStorePort>()
        coEvery { store.findByCode(any(), any()) } answers {
            val code = (invocation.args[0] as String).trim()
            val namespace = invocation.args[1] as String?
            stored.firstOrNull {
                it.code.equals(code, ignoreCase = true) && it.namespace == namespace
            }
        }

        OfferRunAdapter(store, createTransaction, dialUssd).run(
            offerCode = "sms_gitft_11",
            phoneNumbers = listOf("0712345678"),
            amount = 20,
            namespace = clusterId,
        )

        coVerify(exactly = 1) {
            createTransaction(
                match { txn ->
                    txn.offer?.code == "sms_gitft_11" &&
                        txn.namespace == clusterId &&
                        txn.offer?.id == UUID.fromString("11111111-1111-4111-8111-111111111111")
                },
            )
        }
        coVerify(exactly = 1) {
            dialUssd(any(), any(), phone = "0712345678", amount = 20)
        }
    }
}
