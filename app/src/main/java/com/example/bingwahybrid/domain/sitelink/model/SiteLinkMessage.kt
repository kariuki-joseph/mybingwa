package com.example.bingwahybrid.domain.sitelink.model

import com.example.bingwahybrid.domain.sms.model.SmsMessage

open class SiteLinkMessage(
    override val mpesaCode: String,
    override val senderName: String,
    override val senderPhone: String,
    override val amount: Int,
    override val message: String,
    override val time: Long,
) : SmsMessage