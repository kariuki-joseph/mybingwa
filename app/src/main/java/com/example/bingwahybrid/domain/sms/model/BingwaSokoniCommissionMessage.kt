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
        get() = CUSTOMER_PATTERN.find(message)?.groupValues?.get(1) ?: ""

    val totalCommission: Double
        get() = COMMISSION_PATTERN.find(message)?.groupValues?.get(1)?.toDoubleOrNull() ?: 0.0

    companion object {
        private val CUSTOMER_PATTERN = """successfully recommended offer to (\d+)""".toRegex()
        private val COMMISSION_PATTERN = """Commission this week is Ksh\.([\d.]+)""".toRegex()
    }
}