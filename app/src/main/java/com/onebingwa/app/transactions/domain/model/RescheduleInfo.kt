package com.onebingwa.app.transactions.domain.model

import com.onebingwa.app.domain.enums.RescheduleMode
import org.json.JSONObject
import java.util.UUID

data class RescheduleInfo(
    val parentTransactionId: UUID? = null,
    val time: Long,
    val rescheduleMode: RescheduleMode = RescheduleMode.ONCE,
) {
    fun toJson(): JSONObject {
        return JSONObject().apply {
            put("parentTransactionId", parentTransactionId)
            put("time", time)
            put("rescheduleMode", rescheduleMode.name)
        }
    }
}