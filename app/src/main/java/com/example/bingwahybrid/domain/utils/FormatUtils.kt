package com.example.bingwahybrid.domain.utils

import java.text.DecimalFormat

fun formatCurrency(amount: Int): String {
    val formatter = DecimalFormat("#,###")
    return formatter.format(amount)
}

fun formatPhoneToTenDigits(phone: String): String {
    val digitsOnly = phone.filter { it.isDigit() }
    val lastNineDigits = digitsOnly.takeLast(9)
    return "0$lastNineDigits"
}