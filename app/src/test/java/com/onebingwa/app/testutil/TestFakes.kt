package com.onebingwa.app.testutil

import com.onebingwa.app.airtime.domain.repository.BalanceRepository
import com.onebingwa.app.contacts.domain.repository.DeviceContactsRepository
import com.onebingwa.app.contacts.domain.repository.PhonebookSyncLedgerRepository
import com.onebingwa.app.devices.domain.registry.repository.CurrentDeviceRepository
import com.onebingwa.app.devices.domain.registry.repository.DeviceRepository
import com.onebingwa.app.engagebot.domain.lifecycle.EngageBotSessionLifecycle
import com.onebingwa.app.engagebot.domain.repository.EngageBotRepository
import com.onebingwa.app.kubelet.domain.Kubelet
import com.onebingwa.app.ports.inbound.OffersPort
import com.onebingwa.app.ports.outbound.GroupJoinPort
import com.onebingwa.app.ports.outbound.OfferStorePort
import com.onebingwa.app.settings.domain.repository.AccessibilityRepository
import com.onebingwa.app.subscriptions.domain.repository.SubscriptionRepository
import com.onebingwa.app.testutil.fakes.FakeSettingsRepository
import com.onebingwa.app.testutil.fakes.FakeWorkerCredentialStore
import com.onebingwa.app.transactions.domain.repository.OngoingTransactionsRepository
import com.onebingwa.app.transactions.domain.repository.TransactionRepository
import com.onebingwa.app.transactions.infrastructure.repository.OngoingTransactionsRepositoryImpl
import com.onebingwa.app.transactions.ussd.domain.repository.UssdStepsRepository
import io.mockk.clearMocks
import io.mockk.mockk

object TestFakes {
    val settingsRepository = FakeSettingsRepository()
    var ongoingTransactionsRepository: OngoingTransactionsRepository =
        OngoingTransactionsRepositoryImpl()
    val transactionRepository: TransactionRepository = mockk(relaxed = true)
    val offerRepository: OfferStorePort = mockk(relaxed = true)
    val offersPort: OffersPort = mockk(relaxed = true)
    val subscriptionRepository: SubscriptionRepository = mockk(relaxed = true)
    val engageBotRepository: EngageBotRepository = mockk(relaxed = true)
    val engageBotSessionLifecycle: EngageBotSessionLifecycle = mockk(relaxed = true)
    val deviceContactsRepository: DeviceContactsRepository = mockk(relaxed = true)
    val phonebookSyncLedgerRepository: PhonebookSyncLedgerRepository = mockk(relaxed = true)
    val balanceRepository: BalanceRepository = mockk(relaxed = true)
    val ussdStepsRepository: UssdStepsRepository = mockk(relaxed = true)
    val accessibilityRepository: AccessibilityRepository = mockk(relaxed = true)
    val deviceRepository: DeviceRepository = mockk(relaxed = true)
    val currentDeviceRepository: CurrentDeviceRepository = mockk(relaxed = true)
    val workerCredentials = FakeWorkerCredentialStore()
    val groupJoinPort: GroupJoinPort = mockk(relaxed = true)
    val kubelet: Kubelet = mockk(relaxed = true)

    fun reset() {
        settingsRepository.reset()
        workerCredentials.reset()
        ongoingTransactionsRepository.clear()
        clearMocks(
            transactionRepository,
            offerRepository,
            offersPort,
            subscriptionRepository,
            engageBotRepository,
            engageBotSessionLifecycle,
            deviceContactsRepository,
            phonebookSyncLedgerRepository,
            balanceRepository,
            ussdStepsRepository,
            accessibilityRepository,
            deviceRepository,
            currentDeviceRepository,
            groupJoinPort,
            kubelet,
        )
    }
}
