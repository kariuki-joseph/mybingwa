package com.onebingwa.app.domain.app_lifecycle

import android.os.UserManager
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29], manifest = Config.NONE)
class UserUnlockCheckerTest {

    @Test
    fun `robolectric user is credential unlocked`() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val userManager = context.getSystemService(UserManager::class.java)

        assertTrue(userManager.isUserUnlocked)
        assertTrue(UserUnlockChecker.isCredentialUnlocked(context))
        assertTrue(UserUnlockChecker.from(context).isUserUnlocked())
    }
}
