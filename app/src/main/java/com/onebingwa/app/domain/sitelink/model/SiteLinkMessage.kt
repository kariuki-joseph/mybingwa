package com.onebingwa.app.domain.sitelink.model

import com.onebingwa.app.domain.sms.model.SmsMessage

open class SiteLinkMessage(
    override val mpesaCode: String,
    override val senderName: String,
    override val senderPhone: String,
    override val amount: Int,
    override val message: String,
    override val time: Long,
) : SmsMessage