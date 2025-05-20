package com.example.bingwahybrid.data.local.database

import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.enums.OfferTag
import com.example.bingwahybrid.domain.enums.OfferType
import com.example.bingwahybrid.domain.model.EnhancedAutoReply
import com.example.bingwahybrid.domain.model.Offer
import com.example.bingwahybrid.domain.model.TriggerCondition
import com.example.bingwahybrid.domain.repository.EnhancedAutoReplyRepository
import com.example.bingwahybrid.domain.repository.OfferRepository
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.repository.TriggerConditionRepository
import java.util.UUID

class DatabaseInitializer(
    private val settingsRepository: SettingsRepository,
    private val offerRepository: OfferRepository,
    private val enhancedAutoReplyRepository: EnhancedAutoReplyRepository,
    private val triggerConditionRepository: TriggerConditionRepository,
) {
    suspend fun initialize() {
        val dbInitialized = settingsRepository.getSetting(AppSetting.DB_INITIALIZED).toBoolean()
        val enhancedAutoRepliesInitialized = settingsRepository.getSetting(AppSetting.ENHANCED_AUTO_REPLIES_INITIALIZED).toBoolean()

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
        settingsRepository.saveSetting(AppSetting.PROCESS_SITE_LINK_MESSAGES, "true")
    }

    private suspend fun initializeDefaultOffers() {
        val defaultOffers = listOf(
            Offer(
                UUID.randomUUID(),
                "1GB + FREE 1GB - 1 Hr (NEW)",
                "*180*5*2*BH*1*1#",
                25,
                OfferType.DATA,
                OfferTag.OFFER_1
            ),
            Offer(
                UUID.randomUUID(),
                "1.5 GB - 3 Hrs",
                "*180*5*2*BH*2*1#",
                50,
                OfferType.DATA,
                OfferTag.OFFER_2
            ),
            Offer(
                UUID.randomUUID(),
                "350 MBS - 7 Days",
                "*180*5*2*BH*3*1#",
                49,
                OfferType.DATA,
                OfferTag.OFFER_3
            ),
            Offer(
                UUID.randomUUID(),
                "2.5GB - 7 Days",
                "*180*5*2*BH*4*1#",
                300,
                OfferType.DATA,
                OfferTag.OFFER_4
            ),
            Offer(
                UUID.randomUUID(),
                "6GB - 7 Days",
                "*180*5*2*BH*5*1#",
                700,
                OfferType.DATA,
                OfferTag.OFFER_5
            ),
            Offer(
                UUID.randomUUID(),
                "1GB - 1Hr",
                "*180*5*2*BH*6*1#",
                19,
                OfferType.DATA,
                OfferTag.OFFER_6
            ),
            Offer(
                UUID.randomUUID(),
                "250MBS - 24 Hrs",
                "*180*5*2*BH*7*1#",
                20,
                OfferType.DATA,
                OfferTag.OFFER_7
            ),
            Offer(
                UUID.randomUUID(),
                "1GB - 24 Hrs",
                "*180*5*2*BH*8*1#",
                99,
                OfferType.DATA,
                OfferTag.OFFER_8
            ),
            Offer(
                UUID.randomUUID(),
                "1.25GB - Until Midnight",
                "*180*5*2*BH*9*1#",
                55,
                OfferType.DATA,
                OfferTag.OFFER_9
            )
        )
        defaultOffers.forEach { offer -> offerRepository.addOffer(offer) }
    }

    private suspend fun initializeDefaultEnhancedAutoReplies() {
        // Create and insert enhanced auto replies
        val successReplyId = enhancedAutoReplyRepository.insertEnhancedAutoReply(
            EnhancedAutoReply(
                title = "Successful Response",
                message = "Hi <firstName>, Thank you for purchasing from Bingwa Hybrid",
                isActive = true
            )
        )

        val alreadyRecommendedId = enhancedAutoReplyRepository.insertEnhancedAutoReply(
            EnhancedAutoReply(
                title = "Offer Already Recommended",
                message = "Hello <firstName>, you have already purchased this offer today. Please try again tomorrow",
                isActive = true
            )
        )

        val failedRequestId = enhancedAutoReplyRepository.insertEnhancedAutoReply(
            EnhancedAutoReply(
                title = "Failed Request",
                message = "Hello <firstName>, Your request failed. Please hold as we look into the issue",
                isActive = true
            )
        )

        val unavailableOfferId = enhancedAutoReplyRepository.insertEnhancedAutoReply(
            EnhancedAutoReply(
                title = "Unavailable Offer",
                message = "Hi <firstName>, there is no offer matching the amount you have paid. Please pay the correct amount then try again",
                isActive = true
            )
        )

        val appPausedId = enhancedAutoReplyRepository.insertEnhancedAutoReply(
            EnhancedAutoReply(
                title = "App Paused",
                message = "Hi <firstName>, there is an issue affecting our systems. You will however get your offer as soon as they become operational. Thank you",
                isActive = true
            )
        )

        // Create and insert trigger conditions for each auto reply

        // Success trigger
        triggerConditionRepository.insertTriggerCondition(
            TriggerCondition(
                type = "TRANSACTION_STATUS",
                value = "SUCCESS",
                autoReplyId = successReplyId
            )
        )

        // Already recommended trigger
        triggerConditionRepository.insertTriggerCondition(
            TriggerCondition(
                type = "TRANSACTION_STATUS",
                value = "ALREADY_RECOMMENDED",
                autoReplyId = alreadyRecommendedId
            )
        )

        // Failed request trigger
        triggerConditionRepository.insertTriggerCondition(
            TriggerCondition(
                type = "TRANSACTION_STATUS",
                value = "FAILED",
                autoReplyId = failedRequestId
            )
        )

        // Unavailable offer trigger
        triggerConditionRepository.insertTriggerCondition(
            TriggerCondition(
                type = "TRANSACTION_STATUS",
                value = "UNMATCHED",
                autoReplyId = unavailableOfferId
            )
        )

        // App paused trigger
        triggerConditionRepository.insertTriggerCondition(
            TriggerCondition(
                type = "APP_STATE",
                value = "PAUSED",
                autoReplyId = appPausedId
            )
        )
    }
}

