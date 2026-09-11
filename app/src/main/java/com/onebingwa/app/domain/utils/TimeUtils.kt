package com.onebingwa.app.domain.utils

import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

private const val CLOCK_TIME_PATTERN = "HH:mm"

fun formatTimeAgo(timeInMillis: Long, now: Long): String {
    val durationInMillis = now - timeInMillis

    return when {
        durationInMillis < TimeUnit.MINUTES.toMillis(1) -> "Just now"
        durationInMillis < TimeUnit.HOURS.toMillis(1) -> "${
            TimeUnit.MILLISECONDS.toMinutes(
                durationInMillis
            )
        }min ago"

        durationInMillis < TimeUnit.DAYS.toMillis(1) -> {
            val hours = TimeUnit.MILLISECONDS.toHours(durationInMillis)
            val minutes = TimeUnit.MILLISECONDS.toMinutes(durationInMillis) % 60
            if (minutes == 0L) "${hours}h ago" else "${hours}h ${minutes}min ago"
        }

        else -> {
            val calendar = Calendar.getInstance()
            calendar.timeInMillis = now
            calendar.add(Calendar.DAY_OF_YEAR, -1)
            val yesterday = calendar.get(Calendar.DAY_OF_YEAR)

            calendar.timeInMillis = timeInMillis
            val transactionDay = calendar.get(Calendar.DAY_OF_YEAR)

            if (transactionDay == yesterday) {
                val date = Date(timeInMillis)
                val formatter = SimpleDateFormat("HH:mm", Locale.getDefault())
                "Yesterday, ${formatter.format(date)}"

            } else {
                val date = Date(timeInMillis)
                val formatter = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
                formatter.format(date)
            }
        }
    }
}

fun formatDateTime(timeInMillis: Long): String {
    val date = Date(timeInMillis)
    val formatter = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    return formatter.format(date)
}

fun todayRange(): Pair<Long, Long> {
    val calendar = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val startOfDay = calendar.timeInMillis

    calendar.add(Calendar.DAY_OF_MONTH, 1)
    val endOfDay = calendar.timeInMillis - 1

    return startOfDay to endOfDay
}


fun last7DaysRange(): Pair<Long, Long> {
    val calendar = Calendar.getInstance()
    calendar.add(Calendar.DAY_OF_MONTH, -7)
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)
    val startOfDay = calendar.timeInMillis

    val endOfDay = Calendar.getInstance().timeInMillis

    return startOfDay to endOfDay
}


fun last30DaysRange(): Pair<Long, Long> {
    val calendar = Calendar.getInstance()
    calendar.add(Calendar.DAY_OF_MONTH, -30)
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)
    val startOfDay = calendar.timeInMillis

    val endOfDay = Calendar.getInstance().timeInMillis

    return startOfDay to endOfDay
}

fun yesterdayRange(): Pair<Long, Long> {
    val calendar = Calendar.getInstance()
    calendar.add(Calendar.DAY_OF_MONTH, -1)
    val startOfDay = calendar.timeInMillis

    calendar.set(Calendar.HOUR_OF_DAY, 23)
    calendar.set(Calendar.MINUTE, 59)
    calendar.set(Calendar.SECOND, 59)
    calendar.set(Calendar.MILLISECOND, 999)
    val endOfDay = calendar.timeInMillis

    return startOfDay to endOfDay
}

fun getTimeAfterMinutes(minutes: Int): Long {
    return System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(minutes.toLong())
}

fun formatDurationMillis(durationMillis: Long): String {
    val totalMinutes = durationMillis / 60000
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return when {
        hours > 0 && minutes > 0 -> "$hours hour${if (hours > 1) "s" else ""} and $minutes minute${if (minutes > 1) "s" else ""}"
        hours > 0 -> "$hours hour${if (hours > 1) "s" else ""}"
        minutes > 0 -> "$minutes minute${if (minutes > 1) "s" else ""}"
        else -> "less than a minute"
    }
}

fun epochMillisTodayAt(clockTime: String): Long {
    val formatter = DateTimeFormatter.ofPattern(CLOCK_TIME_PATTERN)
    val time = LocalTime.parse(clockTime, formatter)
    return LocalDateTime.of(LocalDate.now(), time)
        .atZone(ZoneId.systemDefault())
        .toInstant()
        .toEpochMilli()
}

fun epochMillisTomorrowAt(clockTime: String): Long {
    val formatter = DateTimeFormatter.ofPattern(CLOCK_TIME_PATTERN)
    val time = LocalTime.parse(clockTime, formatter)
    return LocalDateTime.of(LocalDate.now().plusDays(1), time)
        .atZone(ZoneId.systemDefault())
        .toInstant()
        .toEpochMilli()
}

fun formatAmPm(clockTime: String): String {
    val formatter = DateTimeFormatter.ofPattern(CLOCK_TIME_PATTERN)
    return LocalTime.parse(clockTime, formatter)
        .format(DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault()))
}

fun String?.toLocalTime(): Long? {
    val raw = this?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    return runCatching { Instant.parse(raw).toEpochMilli() }.getOrNull()
        ?: runCatching { OffsetDateTime.parse(raw).toInstant().toEpochMilli() }.getOrNull()
        ?: runCatching {
            LocalDateTime.parse(raw)
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
        }.getOrNull()
}