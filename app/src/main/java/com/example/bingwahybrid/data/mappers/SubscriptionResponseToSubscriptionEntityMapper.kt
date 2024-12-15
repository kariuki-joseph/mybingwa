package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.local.entity.SubscriptionEntity
import com.example.bingwahybrid.data.remote.api.response.SubscriptionResponse
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

fun SubscriptionResponse.toEntity(): SubscriptionEntity {
    return SubscriptionEntity(
        id = UUID.fromString(this.id),
        name = this.name,
        price = this.amount,
        description = this.description,
        duration = this.duration,
        updatedAt = convertToEpochMillis(this.updatedAt)
    )
}

private fun convertToEpochMillis(isoDate: String): Long {
    val dateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
    dateFormat.timeZone = TimeZone.getTimeZone("UTC")
    val date = dateFormat.parse(isoDate)
    return date?.time ?: 0L
}