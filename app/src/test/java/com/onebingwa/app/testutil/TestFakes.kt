package com.onebingwa.app.testutil

import com.onebingwa.app.domain.auth.repository.AuthRepository
import com.onebingwa.app.domain.contacts.repository.DeviceContactsRepository
import com.onebingwa.app.domain.contacts.repository.PhonebookSyncLedgerRepository
import com.onebingwa.app.domain.customers.repository.CustomerRepository
import com.onebingwa.app.domain.devices.repository.CurrentDeviceRepository
import com.onebingwa.app.domain.devices.repository.DeviceRepository
import com.onebingwa.app.domain.devices.repository.LinkedDevicesRepository
import com.onebingwa.app.domain.engagebot.lifecycle.EngageBotSessionLifecycle
import com.onebingwa.app.domain.engagebot.repository.EngageBotRepository
import com.onebingwa.app.domain.features.repository.FeaturePassRepository
import com.onebingwa.app.domain.features.repository.FeatureRepository
import com.onebingwa.app.offers.domain.port.inbound.OffersPort
import com.onebingwa.app.offers.domain.port.outbound.OfferStorePort
import com.onebingwa.app.offers.domain.port.outbound.OfferVerificationPort
import com.onebingwa.app.offers.domain.port.outbound.OfferTransitionRulePort
import com.onebingwa.app.domain.portal.TransactionRelay
import com.onebingwa.app.domain.settings.repository.AccessibilityRepository
import com.onebingwa.app.domain.account.repository.AccountHealthRepository
import com.onebingwa.app.domain.statistics.repository.AgentCommissionRepository
import com.onebingwa.app.domain.settings.repository.AuthorizedSenderRepository
import com.onebingwa.app.domain.settings.repository.AutoReplyRepository
import com.onebingwa.app.domain.statistics.repository.BalanceRepository
import com.onebingwa.app.domain.statistics.repository.CommissionRateRepository
import com.onebingwa.app.domain.settings.repository.DeviceSettingsRepository
import com.onebingwa.app.domain.subscriptions.repository.PaymentRepository
import com.onebingwa.app.domain.settings.repository.SettingsRepository
import com.onebingwa.app.domain.statistics.repository.StatisticsRepository
import com.onebingwa.app.domain.subscriptions.repository.SubscriptionPackageRepository
import com.onebingwa.app.data.transactions.repository.OngoingTransactionsRepositoryImpl
import com.onebingwa.app.domain.transactions.repository.OngoingTransactionsRepository
import com.onebingwa.app.domain.transactions.repository.TransactionRepository
import com.onebingwa.app.domain.security.repository.TokenRepository
import com.onebingwa.app.domain.sitelink.repository.SiteLinkRepository
import com.onebingwa.app.domain.subscriptions.repository.SubscriptionRepository
import com.onebingwa.app.domain.ussd.repository.UssdStepsRepository
import com.onebingwa.app.testutil.fakes.FakeAuthorizedSenderRepository
import com.onebingwa.app.testutil.fakes.FakeDeviceSettingsRepository
import com.onebingwa.app.testutil.fakes.FakeSettingsRepository
import com.onebingwa.app.testutil.fakes.FakeWorkerCredentialStore
import com.onebingwa.app.kubelet.domain.Kubelet
import com.onebingwa.app.worker.domain.GroupJoinPort
import io.mockk.clearMocks
import io.mockk.mockk

object TestFakes {
    val settingsRepository = FakeSettingsRepository()
    val authorizedSenderRepository = FakeAuthorizedSenderRepository()
    val deviceSettingsRepository = FakeDeviceSettingsRepository()

    val customerRepository: CustomerRepository = mockk(relaxed = true)
    var ongoingTransactionsRepository: OngoingTransactionsRepository = OngoingTransactionsRepositoryImpl()
    val transactionRepository: TransactionRepository = mockk(relaxed = true)
    val offerRepository: OfferStorePort = mockk(relaxed = true)
    val offersPort: OffersPort = mockk(relaxed = true)
    val offerVerificationRepository: OfferVerificationPort = mockk(relaxed = true)
    val offerTransitionRuleRepository: OfferTransitionRulePort = mockk(relaxed = true)
    val authRepository: AuthRepository = mockk(relaxed = true)
    val siteLinkRepository: SiteLinkRepository = mockk(relaxed = true)
    val commissionRateRepository: CommissionRateRepository = mockk(relaxed = true)
    val agentCommissionRepository: AgentCommissionRepository = mockk(relaxed = true)
    val statisticsRepository: StatisticsRepository = mockk(relaxed = true)
    val tokenRepository: TokenRepository = mockk(relaxed = true)
    val autoReplyRepository: AutoReplyRepository = mockk(relaxed = true)
    val subscriptionPackageRepository: SubscriptionPackageRepository = mockk(relaxed = true)
    val subscriptionRepository: SubscriptionRepository = mockk(relaxed = true)
    val paymentRepository: PaymentRepository = mockk(relaxed = true)
    val engageBotRepository: EngageBotRepository = mockk(relaxed = true)
    val engageBotSessionLifecycle: EngageBotSessionLifecycle = mockk(relaxed = true)
    val transactionRelay: TransactionRelay = mockk(relaxed = true)
    val deviceContactsRepository: DeviceContactsRepository = mockk(relaxed = true)
    val phonebookSyncLedgerRepository: PhonebookSyncLedgerRepository = mockk(relaxed = true)
    val balanceRepository: BalanceRepository = mockk(relaxed = true)
    val ussdStepsRepository: UssdStepsRepository = mockk(relaxed = true)
    val accessibilityRepository: AccessibilityRepository = mockk(relaxed = true)
    val accountHealthRepository: AccountHealthRepository = mockk(relaxed = true)
    val deviceRepository: DeviceRepository = mockk(relaxed = true)
    val currentDeviceRepository: CurrentDeviceRepository = mockk(relaxed = true)
    val featureRepository: FeatureRepository = mockk(relaxed = true)
    val featurePassRepository: FeaturePassRepository = mockk(relaxed = true)
    val linkedDevicesRepository: LinkedDevicesRepository = mockk(relaxed = true)
    val workerCredentials = FakeWorkerCredentialStore()
    val groupJoinPort: GroupJoinPort = mockk(relaxed = true)
    val kubelet: Kubelet = mockk(relaxed = true)

    fun reset() {
        settingsRepository.reset()
        authorizedSenderRepository.reset()
        deviceSettingsRepository.reset()
        workerCredentials.reset()
        ongoingTransactionsRepository.clear()
        clearMocks(
            customerRepository,
            transactionRepository,
            offerRepository,
            offersPort,
            offerVerificationRepository,
            offerTransitionRuleRepository,
            authRepository,
            siteLinkRepository,
            commissionRateRepository,
            agentCommissionRepository,
            statisticsRepository,
            tokenRepository,
            autoReplyRepository,
            subscriptionPackageRepository,
            subscriptionRepository,
            paymentRepository,
            engageBotRepository,
            engageBotSessionLifecycle,
            transactionRelay,
            deviceContactsRepository,
            phonebookSyncLedgerRepository,
            balanceRepository,
            ussdStepsRepository,
            accessibilityRepository,
            accountHealthRepository,
            deviceRepository,
            currentDeviceRepository,
            featureRepository,
            featurePassRepository,
            linkedDevicesRepository,
            groupJoinPort,
            kubelet,
        )
    }
}
