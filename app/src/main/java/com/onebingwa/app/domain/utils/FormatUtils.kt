package com.onebingwa.app.domain.utils

fun formatPhoneToTenDigits(phone: String): String {
    val digitsOnly = phone.filter { it.isDigit() }
    val lastNineDigits = digitsOnly.takeLast(9)
    return "0$lastNineDigits"
}