package com.example.bingwahybrid.domain.statistics.usecase

import com.example.bingwahybrid.domain.statistics.model.AgentCommission
import com.example.bingwahybrid.testutil.TestFakes
import com.example.bingwahybrid.testutil.UseCaseHiltTest
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coVerify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class GetCommissionForDatesUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: GetCommissionForDatesUseCase

    @Test
    fun `fetches commission for dates and exposes state flow`() = runTest {
        val dates = listOf("2026-07-01", "2026-07-02")

        val flow = useCase(dates)

        assertEquals(useCase.agentCommissions, flow)
        coVerify(exactly = 1) { TestFakes.agentCommissionRepository.fetchCommissionForDates(dates) }
    }
}
