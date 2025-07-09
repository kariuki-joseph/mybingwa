package com.example.bingwahybrid.domain.utils

import java.text.SimpleDateFormat
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

fun formatTimeAgo(timeInMillis: Long): String {
    val now = System.currentTimeMillis()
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
            "${hours}h ${minutes}min ago"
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

fun formatTime(timeInMillis: Long): String {
    val date = Date(timeInMillis)
    val formatter = SimpleDateFormat("hh:mm a", Locale.getDefault())
    return formatter.format(date)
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

fun getNextMidnightPlusOneMinute(): Long {
    val calendar = Calendar.getInstance().apply {
        add(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 1)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    return calendar.timeInMillis
}

fun getTimeAfterMinutes(minutes: Int): Long {
    return System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(minutes.toLong())
}

fun formatTo12Hours(time24Hour: String?): String {
    if (time24Hour == null) return "00:00 AM"
    val time = LocalTime.parse(time24Hour, DateTimeFormatter.ofPattern("HH:mm"))
    return time.format(DateTimeFormatter.ofPattern("hh:mm a"))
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