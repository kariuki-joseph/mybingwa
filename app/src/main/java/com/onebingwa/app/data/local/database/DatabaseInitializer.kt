package com.onebingwa.app.data.local.database

import com.onebingwa.app.domain.enums.AppSetting
import com.onebingwa.app.domain.enums.AutoReplyType
import com.onebingwa.app.offers.domain.enums.OfferTag
import com.onebingwa.app.offers.domain.enums.OfferType
import com.onebingwa.app.domain.model.AutoReply
import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.domain.settings.repository.AutoReplyRepository
import com.onebingwa.app.offers.domain.port.outbound.OfferStorePort
import com.onebingwa.app.domain.settings.repository.SettingsRepository
import java.util.UUID

class DatabaseInitializer(
    private val settingsRepository: SettingsRepository,
    private val offerRepository: OfferStorePort,
    private val autoReplyRepository: AutoReplyRepository,
) {
    suspend fun initialize() {
        val dbInitialized = settingsRepository.getSetting(AppSetting.DB_INITIALIZED).toBoolean()
        val enhancedAutoRepliesInitialized =
            settingsRepository.getSetting(AppSetting.ENHANCED_AUTO_REPLIES_INITIALIZED).toBoolean()

        if (!enhancedAutoRepliesInitialized) {
            initializeDefaultEnhancedAutoReplies()
            settingsRepository.saveSetting(AppSetting.ENHANCED_AUTO_REPLIES_INITIALIZED, "true")
        }

        if (dbInitialized) return

        initializeDefaultSettings()
        initializeDefaultOffers()

        settingsRepository.saveSetting(AppSetting.DB_INITIALIZED, true.toString())
    }

    private suspend fun initializeDefaultSettings() {
        settingsRepository.saveSetting(AppSetting.RECEIVE_PAYMENTS_VIA_SIM_1, "true")
        settingsRepository.saveSetting(AppSetting.RECEIVE_PAYMENTS_VIA_SIM_2, "true")
        settingsRepository.saveSetting(AppSetting.DIAL_USSD_VIA_SIM_1, "true")
        settingsRepository.saveSetting(AppSetting.SEND_SMS_VIA_SIM_1, "true")
        settingsRepository.saveSetting(AppSetting.PROCESS_TILL_MESSAGES, "true")
        settingsRepository.saveSetting(AppSetting.PROCESS_MPESA_MESSAGES, "true")
        settingsRepository.saveSetting(AppSetting.PROCESS_PAY_BILL_MESSAGES, "true")
        settingsRepository.saveSetting(AppSetting.PROCESS_SITE_LINK_MESSAGES, "true")
        settingsRepository.saveSetting(AppSetting.AUTO_SAVE_CONTACTS_SUFFIX, "Bingwa")
    }

    private suspend fun initializeDefaultOffers() {
        val defaultOffers = listOf(
            Offer(
                UUID.randomUUID(),
                "1.5 GB - 3 Hrs",
                "*180*5*2*BH*1*1#",
                50,
                OfferType.DATA,
                OfferTag.OFFER_2,
                autoReschedule = false
            ),
            Offer(
                UUID.randomUUID(),
                "350 MBS - 7 Days",
                "*180*5*2*BH*2*1#",
                49,
                OfferType.DATA,
                OfferTag.OFFER_3,
                autoReschedule = false
            ),
            Offer(
                UUID.randomUUID(),
                "2.5GB - 7 Days",
                "*180*5*2*BH*3*1#",
                300,
                OfferType.DATA,
                OfferTag.OFFER_4,
                autoReschedule = false
            ),
            Offer(
                UUID.randomUUID(),
                "6GB - 7 Days",
                "*180*5*2*BH*4*1#",
                700,
                OfferType.DATA,
                OfferTag.OFFER_5,
                autoReschedule = false,
            ),
            Offer(
                UUID.randomUUID(),
                "1GB - 1Hr",
                "*180*5*2*BH*5*1#",
                19,
                OfferType.DATA,
                OfferTag.OFFER_6,
                autoReschedule = false
            ),
            Offer(
                UUID.randomUUID(),
                "250MBS - 24 Hrs",
                "*180*5*2*BH*6*1#",
                20,
                OfferType.DATA,
                OfferTag.OFFER_7,
                autoReschedule = false
            ),
            Offer(
                UUID.randomUUID(),
                "1GB - 24 Hrs",
                "*180*5*2*BH*7*1#",
                99,
                OfferType.DATA,
                OfferTag.OFFER_8,
                autoReschedule = false
            ),
            Offer(
                UUID.randomUUID(),
                "1.25GB - Until Midnight",
                "*180*5*2*BH*8*1#",
                55,
                OfferType.DATA,
                OfferTag.OFFER_9,
                autoReschedule = false
            )
        )

        defaultOffers.forEach { offer -> offerRepository.addOffer(offer) }
    }

    private suspend fun initializeDefaultEnhancedAutoReplies() {
        autoReplyRepository.addAutoReply(
            AutoReply(
                title = "Successful Response",
                message = "Hi <firstName>, Thank you for purchasing from OneBingwa",
                type = AutoReplyType.SUCCESS,
                isActive = false,
            )
        )

        autoReplyRepository.addAutoReply(
            AutoReply(
                title = "Offer Already Recommended",
                message = "Hello <firstName>, you have already purchased this offer today. Please try again tomorrow",
                type = AutoReplyType.ALREADY_RECOMMENDED,
                isActive = false,
            )
        )

        autoReplyRepository.addAutoReply(
            AutoReply(
                title = "Failed Request",
                message = "Hello <firstName>, Your request failed. Please hold as we look into the issue",
                type = AutoReplyType.FAILED,
                isActive = false,
            )
        )

        autoReplyRepository.addAutoReply(
            AutoReply(
                title = "Unavailable Offer",
                message = "Hi <firstName>, there is no offer matching the amount you have paid. Please pay the correct amount then try again",
                type = AutoReplyType.OFFER_UNAVAILABLE,
                isActive = false,
            )
        )

        autoReplyRepository.addAutoReply(
            AutoReply(
                title = "App Paused",
                message = "Hi <firstName>, there is an issue affecting our systems. You will however get your offer as soon as they become operational. Thank you",
                type = AutoReplyType.APP_PAUSED,
                isActive = false,
            )
        )
        autoReplyRepository.addAutoReply(
            AutoReply(
                title = "Customer Blacklisted",
                message = "Hi <firstName>, there is an issue affecting your account. Please reach out to us for assistance",
                type = AutoReplyType.CUSTOMER_BLOCKED,
                isActive = false,
            )
        )
    }
}