package com.example.bingwahybrid.testutil

import com.example.bingwahybrid.domain.auth.repository.AuthRepository
import com.example.bingwahybrid.domain.contacts.repository.DeviceContactsRepository
import com.example.bingwahybrid.domain.contacts.repository.PhonebookSyncLedgerRepository
import com.example.bingwahybrid.domain.customers.repository.CustomerRepository
import com.example.bingwahybrid.domain.devices.repository.CurrentDeviceRepository
import com.example.bingwahybrid.domain.devices.repository.DeviceRepository
import com.example.bingwahybrid.domain.devices.repository.LinkedDevicesRepository
import com.example.bingwahybrid.domain.engagebot.lifecycle.EngageBotSessionLifecycle
import com.example.bingwahybrid.domain.engagebot.repository.EngageBotRepository
import com.example.bingwahybrid.domain.features.repository.FeaturePassRepository
import com.example.bingwahybrid.domain.features.repository.FeatureRepository
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import com.example.bingwahybrid.domain.offers.repository.OfferVerificationRepository
import com.example.bingwahybrid.domain.offers.workflows.repository.OfferTransitionRuleRepository
import com.example.bingwahybrid.domain.portal.TransactionRelay
import com.example.bingwahybrid.domain.settings.repository.AccessibilityRepository
import com.example.bingwahybrid.domain.account.repository.AccountHealthRepository
import com.example.bingwahybrid.domain.statistics.repository.AgentCommissionRepository
import com.example.bingwahybrid.domain.settings.repository.AuthorizedSenderRepository
import com.example.bingwahybrid.domain.settings.repository.AutoReplyRepository
import com.example.bingwahybrid.domain.statistics.repository.BalanceRepository
import com.example.bingwahybrid.domain.statistics.repository.CommissionRateRepository
import com.example.bingwahybrid.domain.settings.repository.DeviceSettingsRepository
import com.example.bingwahybrid.domain.subscriptions.repository.PaymentRepository
import com.example.bingwahybrid.domain.settings.repository.SettingsRepository
import com.example.bingwahybrid.domain.statistics.repository.StatisticsRepository
import com.example.bingwahybrid.domain.subscriptions.repository.SubscriptionPackageRepository
import com.example.bingwahybrid.data.transactions.repository.OngoingTransactionsRepositoryImpl
import com.example.bingwahybrid.domain.transactions.repository.OngoingTransactionsRepository
import com.example.bingwahybrid.domain.transactions.repository.TransactionRepository
import com.example.bingwahybrid.domain.security.repository.TokenRepository
import com.example.bingwahybrid.domain.sitelink.repository.SiteLinkRepository
import com.example.bingwahybrid.domain.subscriptions.repository.SubscriptionRepository
import com.example.bingwahybrid.domain.ussd.repository.UssdStepsRepository
import com.example.bingwahybrid.testutil.fakes.FakeAuthorizedSenderRepository
import com.example.bingwahybrid.testutil.fakes.FakeDeviceSettingsRepository
import com.example.bingwahybrid.testutil.fakes.FakeSettingsRepository
import io.mockk.clearMocks
import io.mockk.mockk

object TestFakes {
    val settingsRepository = FakeSettingsRepository()
    val authorizedSenderRepository = FakeAuthorizedSenderRepository()
    val deviceSettingsRepository = FakeDeviceSettingsRepository()

    val customerRepository: CustomerRepository = mockk(relaxed = true)
    var ongoingTransactionsRepository: OngoingTransactionsRepository = OngoingTransactionsRepositoryImpl()
    val transactionRepository: TransactionRepository = mockk(relaxed = true)
    val offerRepository: OfferRepository = mockk(relaxed = true)
    val offerVerificationRepository: OfferVerificationRepository = mockk(relaxed = true)
    val offerTransitionRuleRepository: OfferTransitionRuleRepository = mockk(relaxed = true)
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

    fun reset() {
        settingsRepository.reset()
        authorizedSenderRepository.reset()
        deviceSettingsRepository.reset()
        ongoingTransactionsRepository.clear()
        clearMocks(
            customerRepository,
            transactionRepository,
            offerRepository,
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
        )
    }
}
