package com.example.bingwahybrid.domain.usecase

class FormatUssdUseCase {
    operator fun invoke(ussdCode: String, phone: String, amount: Int = 0): String {
        return ussdCode.replace("BH", phone).replace("AMT", amount.toString())
    }
}