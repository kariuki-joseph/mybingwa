package com.onebingwa.app.transactions.engine

class FormatUssdUseCase {
    operator fun invoke(ussdCode: String, phone: String, amount: Int = 0): String {
        // Replace BH4 before BH so "*BH4*" is not partially matched by "BH".
        return ussdCode
            .replace("BH4", phone)
            .replace("BH", phone)
            .replace("AMT", amount.toString())
    }
}