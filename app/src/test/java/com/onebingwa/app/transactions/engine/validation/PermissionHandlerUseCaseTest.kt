package com.onebingwa.app.transactions.engine.validation

import com.onebingwa.app.testutil.UseCaseHiltTest
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Assert.assertFalse
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class PermissionHandlerUseCaseTest : UseCaseHiltTest() {

    @Inject
    lateinit var useCase: PermissionHandlerUseCase

    @Test
    fun `reports missing permissions in robolectric environment`() {
        val hasPermissions = useCase.hasNecessaryPermissions()

        assertFalse(hasPermissions)
    }
}
