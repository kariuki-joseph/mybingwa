package com.example.bingwahybrid.domain.model

sealed class AutoReplyPlaceHolder(val key: String, val description: String) {
    data object FirstName : AutoReplyPlaceHolder("<firstName>", "Customer's first name")
    data object Surname : AutoReplyPlaceHolder("<surname>", "Customer's surname")
    data object MpesaCode : AutoReplyPlaceHolder("<mpesaCode>", "M-Pesa transaction code")
    data object Amount : AutoReplyPlaceHolder("<amount>", "Amount paid by the customer")
    data object OfferName :
        AutoReplyPlaceHolder("<offerName>", "Name you have given this offer amount")

    data object OfferPrice : AutoReplyPlaceHolder("<offerPrice>", "Actual price for current offer")

    companion object {
        fun replacePlaceholders(
            message: String,
            transaction: Transaction,
        ): String {
            val customer = transaction.customer
            val customerNameParts = customer.name.split(" ")
            val firstName = customerNameParts.firstOrNull() ?: ""
            val surname = customerNameParts.lastOrNull() ?: ""

            val replacements = mapOf(
                FirstName.key to firstName,
                Surname.key to surname,
                MpesaCode.key to transaction.mpesaCode.toString(),
                Amount.key to transaction.amount.toString(),
                OfferName.key to (transaction.offer?.name ?: "null"),
                OfferPrice.key to transaction.offer?.price.toString()
            )

            return replacements.entries.fold(message) { acc, (key, value) ->
                acc.replace(key, value)
            }
        }

        fun allPlaceHolders(): List<AutoReplyPlaceHolder> {
            return listOf(FirstName, Surname, MpesaCode, Amount, OfferName, OfferPrice)
        }
    }
}
