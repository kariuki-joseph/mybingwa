package com.example.bingwahybrid.presentation.customers.utils

fun isPhoneNumberDisplayName(name: String, phone: String): Boolean {
    val trimmed = name.trim()
    if (trimmed.isEmpty()) return true
    if (trimmed == phone.trim()) return true
    val digitCount = trimmed.count { it.isDigit() }
    return digitCount >= trimmed.length / 2 && digitCount >= 6
}

fun customerInitials(name: String): String {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    if (parts.isEmpty()) return "?"
    if (parts.size == 1) return parts.first().take(1).uppercase()
    return "${parts.first().take(1)}${parts.last().take(1)}".uppercase()
}
