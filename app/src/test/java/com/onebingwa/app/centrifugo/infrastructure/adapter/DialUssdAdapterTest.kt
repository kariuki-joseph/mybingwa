package com.onebingwa.app.centrifugo.infrastructure.adapter

import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.transactions.domain.usecases.CreateTransactionUseCase
import com.onebingwa.app.transactions.engine.DialUssdUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.coVerifyOrder
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DialUssdAdapterTest {

    private val createTransactionUseCase: CreateTransactionUseCase = mockk()
    private val dialUssdUseCase: DialUssdUseCase = mockk(relaxed = true)
    private val adapter = DialUssdAdapter(createTransactionUseCase, dialUssdUseCase)

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `persists transaction before dialing`() = runTest {
        val created = slot<Transaction>()
        coEvery { createTransactionUseCase(capture(created)) } answers { created.captured }

        adapter.dial(ussdCode = "*144#", simSlot = 0)

        assertEquals(TransactionType.QUICK_DIAL, created.captured.type)
        assertEquals("*144#", created.captured.offer?.ussdCode)
        assertFalse(created.captured.offer!!.autoRetry)
        assertTrue(created.captured.offer!!.namespace.isBlank())
        coVerify(exactly = 1) { createTransactionUseCase(created.captured) }
        coVerify(exactly = 1) { dialUssdUseCase(created.captured, any()) }
        coVerifyOrder {
            createTransactionUseCase(any())
            dialUssdUseCase(any(), any())
        }
    }
}
