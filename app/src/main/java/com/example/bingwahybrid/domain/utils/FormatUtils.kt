package com.example.bingwahybrid.domain.utils

import java.text.DecimalFormat

fun formatCurrency(amount: Int): String {
    val formatter = DecimalFormat("#,###")
    return formatter.format(amount)
}
