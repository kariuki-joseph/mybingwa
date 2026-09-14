package com.onebingwa.app.worker.presentation

import com.onebingwa.app.home.application.HomeFacade
import com.onebingwa.app.ports.inbound.DevicesPort
import com.onebingwa.app.domain.enums.AppSetting
import com.onebingwa.app.offers.domain.enums.OfferType
import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.offers.domain.model.OfferVerificationInfo
import com.onebingwa.app.offers.domain.model.OfferStep
import com.onebingwa.app.offers.domain.enums.InputMode
import com.onebingwa.app.offers.domain.enums.StepType
import com.onebingwa.app.ports.inbound.OffersPort
import com.onebingwa.app.sim.domain.AvailableSim
import com.onebingwa.app.sim.domain.PreferredSimUseCase
import com.onebingwa.app.testutil.fakes.FakeSettingsRepository
import com.onebingwa.app.testutil.fakes.FakeSimCardService
import com.onebingwa.app.testutil.fakes.FakeWorkerCredentialStore
import com.onebingwa.app.worker.domain.ClusterCapability
import com.onebingwa.app.worker.domain.GroupConfigSynchronizer
import com.onebingwa.app.worker.domain.GroupEnrollment
import com.onebingwa.app.worker.domain.GroupSummary
import com.onebingwa.app.worker.domain.GroupWorkerProfile
import com.onebingwa.app.ports.outbound.GroupJoinPort
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class JoinGroupViewModelTest {

    private val qr =
        """{"v":1,"u":"https://api.onebingwa.com/api/v1/cluster-enrollments","t":"7f2a9c1b.0Kq8vR1nYw3hT5uE2pL9sA7cD4fG6jM"}"""

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `joining a second group keeps the first group partition`() = runBlocking {
        val offer = Offer.reconstitute(
            id = UUID.randomUUID(),
            name = "Cluster Data",
            ussdCode = "*544*250#",
            price = 55,
            type = OfferType.DATA,
        )
        val verification = OfferVerificationInfo.reconstitute(
            offerId = offer.id,
            code = "250mbs.544",
            version = 1,
            steps = listOf(
                OfferStep(
                    type = StepType.INPUT,
                    inputMode = InputMode.STATIC,
                    inputValue = "1",
                ),
            ),
        )
        val enrollment = GroupEnrollment.create(
            namespace = "cluster-new",
            clusterName = "New Cluster",
            capabilities = listOf(ClusterCapability.RUN_USSD),
            deviceId = "otter-7k",
            deviceName = "Cedar",
            credential = "dk_test_new",
        )
        val groupJoinPort = mockk<GroupJoinPort>()
        val offersPort = mockk<OffersPort>(relaxed = true)
        coEvery { groupJoinPort.preview(any()) } returns enrollment.clusterName
        coEvery { groupJoinPort.enroll(any(), any()) } returns enrollment
        coEvery {
            groupJoinPort.downloadGroupOffers(any(), "cluster-new")
        } returns listOf(
            com.onebingwa.app.offers.domain.model.LocalOffer(
                id = offer.id,
                ussdCode = offer.ussdCode,
                steps = verification.steps,
            ),
        )
        coEvery { groupJoinPort.downloadGroupProfile(any()) } returns profileWithOffers("cluster-new")

        val credentials = FakeWorkerCredentialStore()
        credentials.save("dk_test_old", "cluster-old", "Old Cluster", listOf(ClusterCapability.RUN_USSD))
        credentials.updateMembership("cluster-old") { it.copy(offerIds = setOf("offer-old")) }

        val viewModel = joinViewModel(groupJoinPort, offersPort, credentials)

        viewModel.onQrScanned(qr)
        awaitJoined(viewModel)

        assertEquals(listOf("cluster-old", "cluster-new"), credentials.getMemberships().map { it.namespace })
        assertEquals(setOf("offer-old"), credentials.getMembership("cluster-old")?.offerIds)
        assertEquals(
            setOf("cluster-new/${offer.id}"),
            credentials.getMembership("cluster-new")?.offerIds,
        )
        coVerify(exactly = 0) { offersPort.clearLocalClusterOffers() }
        coVerify {
            groupJoinPort.downloadGroupOffers(
                "https://api.onebingwa.com/api/v1/worker/groups/cluster-new/offers",
                "cluster-new",
            )
        }
        coVerify {
            offersPort.createVerified(
                match { it.id == offer.id && it.namespace == "cluster-new" && it.ussdCode == offer.ussdCode },
                match { it.offerId == offer.id && it.namespace == "cluster-new" },
            )
        }
    }

    @Test
    fun `messages-only join does not download or wipe other group offers`() = runBlocking {
        val enrollment = GroupEnrollment.create(
            namespace = "cluster-messages",
            clusterName = "Messages Only",
            capabilities = listOf(ClusterCapability.SEND_MESSAGES),
            deviceId = "otter-7k",
            deviceName = "Cedar",
            credential = "dk_test_new",
        )
        val groupJoinPort = mockk<GroupJoinPort>()
        val offersPort = mockk<OffersPort>(relaxed = true)
        coEvery { groupJoinPort.preview(any()) } returns enrollment.clusterName
        coEvery { groupJoinPort.enroll(any(), any()) } returns enrollment
        coEvery { groupJoinPort.downloadGroupProfile(any()) } returns GroupWorkerProfile(
            groups = listOf(
                GroupSummary(
                    namespace = "cluster-messages",
                    name = "Messages Only",
                    capabilities = listOf(ClusterCapability.SEND_MESSAGES),
                ),
            ),
        )
        val credentials = FakeWorkerCredentialStore()
        credentials.save("dk_old", "cluster-old", "Old Cluster", listOf(ClusterCapability.RUN_USSD))

        val viewModel = joinViewModel(groupJoinPort, offersPort, credentials)

        viewModel.onQrScanned(qr)
        awaitJoined(viewModel)

        coVerify(exactly = 0) { offersPort.clearLocalClusterOffers() }
        coVerify(exactly = 0) { groupJoinPort.downloadGroupOffers(any(), any()) }
        coVerify(exactly = 0) { offersPort.createVerified(any(), any()) }
        assertEquals(2, credentials.getMemberships().size)
    }

    @Test
    fun `join with one SIM skips the picker and finishes`() = runBlocking {
        val (viewModel, settings) = joinWithSims(
            AvailableSim(slot = 2, subscriptionId = 42, displayName = "Safaricom"),
        )

        viewModel.onQrScanned(qr)
        awaitJoined(viewModel)

        assertNull(viewModel.uiState.value.preferredSimPrompt)
        assertEquals("true", settings.getSetting(AppSetting.DIAL_USSD_VIA_SIM_2))
    }

    @Test
    fun `join with two SIMs confirms preferred SIM before finishing`() = runBlocking {
        val (viewModel, settings) = joinWithSims(
            AvailableSim(slot = 1, subscriptionId = 11, displayName = "SIM 1"),
            AvailableSim(slot = 2, subscriptionId = 22, displayName = "Work"),
        )

        viewModel.onQrScanned(qr)
        val prompt = awaitPreferredSim(viewModel)

        assertFalse(viewModel.uiState.value.joined)
        assertEquals(listOf(1, 2), prompt.sims.map { it.slot })

        viewModel.confirmPreferredSim(2)
        awaitJoined(viewModel)

        assertNull(viewModel.uiState.value.preferredSimPrompt)
        assertEquals("true", settings.getSetting(AppSetting.DIAL_USSD_VIA_SIM_2))
        assertEquals("1:11|2:22", settings.getSetting(AppSetting.CONFIRMED_USSD_SIM_CONFIG))
    }

    private fun joinViewModel(
        groupJoinPort: GroupJoinPort,
        offersPort: OffersPort,
        credentials: FakeWorkerCredentialStore,
        preferredSim: PreferredSimUseCase = PreferredSimUseCase(
            FakeSimCardService(),
            FakeSettingsRepository(),
        ),
    ): JoinGroupViewModel {
        return JoinGroupViewModel(
            groupJoinPort = groupJoinPort,
            groupConfig = GroupConfigSynchronizer(groupJoinPort, offersPort, credentials),
            devicesPort = mockk(relaxed = true),
            homeFacade = mockk<HomeFacade>(relaxed = true),
            preferredSim = preferredSim,
        )
    }

    private fun joinWithSims(vararg sims: AvailableSim): Pair<JoinGroupViewModel, FakeSettingsRepository> {
        val enrollment = GroupEnrollment.create(
            namespace = "cluster-new",
            clusterName = "New Cluster",
            capabilities = listOf(ClusterCapability.RUN_USSD),
            deviceId = "otter-7k",
            deviceName = "Cedar",
            credential = "dk_test_new",
        )
        val groupJoinPort = mockk<GroupJoinPort>()
        val offersPort = mockk<OffersPort>(relaxed = true)
        coEvery { groupJoinPort.preview(any()) } returns enrollment.clusterName
        coEvery { groupJoinPort.enroll(any(), any()) } returns enrollment
        coEvery { groupJoinPort.downloadGroupOffers(any(), any()) } returns emptyList()
        coEvery { groupJoinPort.downloadGroupProfile(any()) } returns profileWithOffers("cluster-new")
        val settings = FakeSettingsRepository()
        val viewModel = joinViewModel(
            groupJoinPort = groupJoinPort,
            offersPort = offersPort,
            credentials = FakeWorkerCredentialStore(),
            preferredSim = PreferredSimUseCase(FakeSimCardService(sims.toList()), settings),
        )
        return viewModel to settings
    }

    private fun profileWithOffers(namespace: String) = GroupWorkerProfile(
        groups = listOf(
            GroupSummary(
                namespace = namespace,
                name = namespace,
                offersHref = "https://api.onebingwa.com/api/v1/worker/groups/$namespace/offers",
            ),
        ),
    )

    private fun awaitPreferredSim(viewModel: JoinGroupViewModel) =
        awaitState(viewModel, "preferred SIM") { it.preferredSimPrompt != null }.preferredSimPrompt
            ?: throw AssertionError("Preferred SIM prompt missing")

    private fun awaitJoined(viewModel: JoinGroupViewModel) {
        awaitState(viewModel, "join") { it.joined }
    }

    private fun awaitState(
        viewModel: JoinGroupViewModel,
        label: String,
        predicate: (JoinGroupUiState) -> Boolean,
    ): JoinGroupUiState {
        val deadline = System.currentTimeMillis() + 5_000
        while (System.currentTimeMillis() < deadline) {
            val state = viewModel.uiState.value
            if (predicate(state)) return state
            if (state.error != null) {
                throw AssertionError("Join failed: ${state.error}")
            }
            Thread.sleep(50)
        }
        throw AssertionError("Timed out waiting for $label: ${viewModel.uiState.value}")
    }
}
