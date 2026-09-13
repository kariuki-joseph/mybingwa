package com.onebingwa.app.transactions.engine.validation

import android.app.Activity
import android.content.Context
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.testutil.fixtures.CommonFixtures
import com.onebingwa.app.transactions.engine.validation.enums.ValidationResult
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PermissionValidatorTest {

    @Test
    fun `succeeds when call and phone-state permissions are granted`() = runTest {
        val handler = mockk<PermissionHandlerUseCase>()
        every { handler.hasNecessaryPermissions() } returns true
        val validator = PermissionValidator(handler, mockk())

        val result = validator.validate(CommonFixtures.transaction())

        assertTrue(result is ValidationResult.Success)
        verify(exactly = 0) { handler.requestNecessaryPermissions(any()) }
    }

    @Test
    fun `fails without crashing when permissions are missing and context is not an activity`() =
        runTest {
            val handler = mockk<PermissionHandlerUseCase>(relaxed = true)
            every { handler.hasNecessaryPermissions() } returns false
            val context = mockk<Context>(relaxed = true)
            val validator = PermissionValidator(handler, context)

            val result = validator.validate(CommonFixtures.transaction())

            assertTrue(result is ValidationResult.Failure)
            result as ValidationResult.Failure
            assertEquals(TransactionStatus.FAILED, result.status)
            verify(exactly = 0) { handler.requestNecessaryPermissions(any()) }
        }

    @Test
    fun `requests permissions when an activity context is available`() = runTest {
        val handler = mockk<PermissionHandlerUseCase>(relaxed = true)
        every { handler.hasNecessaryPermissions() } returns false
        val activity = mockk<Activity>(relaxed = true)
        val validator = PermissionValidator(handler, activity)

        val result = validator.validate(CommonFixtures.transaction())

        assertTrue(result is ValidationResult.Failure)
        verify(exactly = 1) { handler.requestNecessaryPermissions(activity) }
    }
}
