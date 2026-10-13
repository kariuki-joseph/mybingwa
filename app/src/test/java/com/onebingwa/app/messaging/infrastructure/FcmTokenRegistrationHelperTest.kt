package com.onebingwa.app.messaging.infrastructure

import com.onebingwa.app.messaging.infrastructure.fcm.FcmTokenRegistrationHelper
import com.onebingwa.app.devices.application.ports.inbound.DeviceRegistryPort
import com.onebingwa.app.devices.application.ports.outbound.DeviceRemotePort
import com.onebingwa.app.testutil.fakes.FakeWorkerCredentialStore
import com.onebingwa.app.worker.domain.CONNECT_NAMESPACE
import com.onebingwa.app.worker.domain.MembershipKind
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FcmTokenRegistrationHelperTest {

    @Test
    fun `caches token and skips remote when device has no API key`() = runTest {
        val remote = mockk<DeviceRemotePort>(relaxed = true)
        val registry = InMemoryDeviceRegistry()
        val helper = FcmTokenRegistrationHelper(registry, remote, FakeWorkerCredentialStore())

        helper.registerToken("tok-abc")

        assertEquals("tok-abc", registry.getMyFcmToken())
        coVerify(exactly = 0) { remote.registerFcmToken(any()) }
    }

    @Test
    fun `does not send a blank token`() = runTest {
        val remote = mockk<DeviceRemotePort>(relaxed = true)
        val registry = InMemoryDeviceRegistry()
        val credentials = enrolledCredentials()
        val helper = FcmTokenRegistrationHelper(registry, remote, credentials)

        helper.registerToken("   ")

        assertNull(registry.getMyFcmToken())
        coVerify(exactly = 0) { remote.registerFcmToken(any()) }
    }

    @Test
    fun `does not send a token longer than 512`() = runTest {
        val remote = mockk<DeviceRemotePort>(relaxed = true)
        val registry = InMemoryDeviceRegistry()
        val helper = FcmTokenRegistrationHelper(registry, remote, enrolledCredentials())

        helper.registerToken("a".repeat(513))

        assertNull(registry.getMyFcmToken())
        coVerify(exactly = 0) { remote.registerFcmToken(any()) }
    }

    @Test
    fun `registers with backend when device has an API key`() = runTest {
        val remote = mockk<DeviceRemotePort>(relaxed = true)
        val registry = InMemoryDeviceRegistry()
        val helper = FcmTokenRegistrationHelper(registry, remote, enrolledCredentials())

        helper.registerToken("tok-abc")

        assertEquals("tok-abc", registry.getMyFcmToken())
        coVerify(exactly = 1) { remote.registerFcmToken("tok-abc") }
    }

    @Test
    fun `does not require the token back from a successful PUT`() = runTest {
        val remote = mockk<DeviceRemotePort>()
        coEvery { remote.registerFcmToken("tok-abc") } returns Unit
        val helper = FcmTokenRegistrationHelper(
            InMemoryDeviceRegistry(),
            remote,
            enrolledCredentials(),
        )

        helper.registerToken("tok-abc")

        coVerify(exactly = 1) { remote.registerFcmToken("tok-abc") }
    }

    @Test
    fun `skips a second PUT for the same token`() = runTest {
        val remote = mockk<DeviceRemotePort>(relaxed = true)
        val helper = FcmTokenRegistrationHelper(
            InMemoryDeviceRegistry(),
            remote,
            enrolledCredentials(),
        )

        helper.registerToken("tok-abc")
        helper.registerToken("tok-abc")

        coVerify(exactly = 1) { remote.registerFcmToken("tok-abc") }
    }

    @Test
    fun `does not fail loudly when remote registration fails`() = runTest {
        val remote = mockk<DeviceRemotePort>()
        coEvery { remote.registerFcmToken(any()) } throws Exception("unauthorized")
        val registry = InMemoryDeviceRegistry()
        val helper = FcmTokenRegistrationHelper(registry, remote, enrolledCredentials())

        helper.registerToken("tok-abc")

        assertEquals("tok-abc", registry.getMyFcmToken())
    }

    private fun enrolledCredentials(): FakeWorkerCredentialStore {
        return FakeWorkerCredentialStore().apply {
            save(
                credential = "dk_test",
                namespace = CONNECT_NAMESPACE,
                clusterName = "Connect",
                capabilities = emptyList(),
                description = "",
                kind = MembershipKind.CONNECT,
                webhookUrl = "",
            )
        }
    }

    private class InMemoryDeviceRegistry : DeviceRegistryPort {
        private var token: String? = null

        override suspend fun updateDeviceToken(connectId: String, token: String) {
            this.token = token
        }

        override fun getMyFcmToken(): String? = token
    }
}
