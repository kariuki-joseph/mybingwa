package com.onebingwa.app.domain.model

import com.onebingwa.app.domain.enums.AutoReplyType

data class AutoReply(
    val id: Long = 0,
    val title: String,
    val message: String,
    val isActive: Boolean = false,
    val type: AutoReplyType,
    val amount: Int? = null,
)