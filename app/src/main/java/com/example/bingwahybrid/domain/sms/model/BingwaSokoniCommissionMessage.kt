package com.example.bingwahybrid.domain.sms.model

data class BingwaSokoniCommissionMessage(
    override val mpesaCode: String = "",
    override val senderName: String = SmsSender.SAFARICOM,
    override val senderPhone: String = "",
    override val amount: Int = 0,
    override val message: String,
    override val time: Long = System.currentTimeMillis(),
) : SmsMessage {
    val customerNumber: String
        get() = CUSTOMER_PATTERN.find(message)?.groupValues?.get(1)?.takeLast(9)?.let { "0$it" } ?: ""

    companion object {
        private val CUSTOMER_PATTERN = """successfully recommended offer to (\d+)\.?""".toRegex()
    }
}