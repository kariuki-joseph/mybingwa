package com.example.bingwahybrid.domain.utils

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Message
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Error
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.ModeStandby
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.bingwahybrid.domain.offers.enums.OfferType
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.sms.utils.isAlreadyRecommendedResponse

fun getIconForTransactionStatus(status: TransactionStatus, responseMessage: String): ImageVector {
    return when (status) {
        TransactionStatus.SCHEDULED -> Icons.Filled.HourglassEmpty
        TransactionStatus.PROCESSING -> Icons.Filled.HourglassEmpty
        TransactionStatus.SUCCESS -> Icons.Filled.Check
        TransactionStatus.FAILED -> if (isAlreadyRecommendedResponse(responseMessage)) Icons.Outlined.Close else Icons.Filled.Refresh
        TransactionStatus.FAILED_ALREADY_RECOMMENDED -> Icons.Outlined.Close
        TransactionStatus.UNMATCHED -> Icons.Filled.Info
        TransactionStatus.RESCHEDULED -> Icons.Filled.Schedule
        TransactionStatus.PAUSED -> Icons.Filled.Pause
        TransactionStatus.BLOCKED -> Icons.Filled.Block
        TransactionStatus.FAILED_OFFER_DEACTIVATED -> Icons.Outlined.Cancel
        TransactionStatus.ENGAGE_BOT_ACTIVE -> Icons.Outlined.AutoFixHigh
        TransactionStatus.PENDING_AWAITING_COMMISSION -> Icons.Outlined.ModeStandby
    }
}

fun getIconForOfferType(offerType: OfferType): ImageVector {
    return when (offerType) {
        OfferType.DATA -> Icons.Outlined.Language
        OfferType.VOICE -> Icons.Outlined.Phone
        OfferType.SMS -> Icons.AutoMirrored.Outlined.Message
        OfferType.NONE -> Icons.Outlined.Error
    }
}