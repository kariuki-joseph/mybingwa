package com.example.bingwahybrid.domain.model

import com.example.bingwahybrid.domain.customers.model.Customer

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
            val values = buildValueMap(transaction)
            return renderTemplate(message, values)
        }

        fun renderTemplate(
            template: String,
            values: Map<String, String>
        ): String {
            val normalizedValues = normalizeKeys(values)
            var result = template

            result = processOptionalBlocks(result, normalizedValues)
            result = processPlaceholdersWithDefaults(result, normalizedValues)
            result = processSimplePlaceholders(result, normalizedValues)
            result = processLegacyPlaceholders(result, normalizedValues)

            return result.trim()
        }

        fun template(
            templateString: String,
            builder: MutableMap<String, String>.() -> Unit
        ): String {
            val values = mutableMapOf<String, String>().apply(builder)
            return renderTemplate(templateString, values)
        }

        fun buildValueMap(transaction: Transaction): Map<String, String> {
            val customer = transaction.customer
            val customerNameParts = customer.name.split(" ")
            val firstName = customerNameParts.firstOrNull() ?: ""
            val surname = customerNameParts.lastOrNull() ?: ""

            return mapOf(
                "firstName" to firstName,
                "first_name" to firstName,
                "surname" to surname,
                "mpesaCode" to (transaction.mpesaCode ?: ""),
                "mpesa_code" to (transaction.mpesaCode ?: ""),
                "amount" to transaction.amount.toString(),
                "offerName" to (transaction.offer?.name ?: ""),
                "offer_name" to (transaction.offer?.name ?: ""),
                "offerPrice" to (transaction.offer?.price?.toString() ?: ""),
                "offer_price" to (transaction.offer?.price?.toString() ?: ""),
                "phone" to customer.phone
            )
        }

        fun buildValueMapFromCustomer(customer: Customer): Map<String, String> {
            val customerNameParts = customer.name.split(" ")
            val firstName = customerNameParts.firstOrNull() ?: ""
            val surname = customerNameParts.lastOrNull() ?: ""

            return mapOf(
                "firstName" to firstName,
                "first_name" to firstName,
                "surname" to surname,
                "phone" to customer.phone
            )
        }

        private fun normalizeKeys(values: Map<String, String>): Map<String, String> {
            val normalized = mutableMapOf<String, String>()
            values.forEach { (key, value) ->
                normalized[key] = value
                val camelCase = key.toCamelCase()
                val snakeCase = key.toSnakeCase()
                if (camelCase != key) normalized[camelCase] = value
                if (snakeCase != key) normalized[snakeCase] = value
            }
            return normalized
        }

        private fun processOptionalBlocks(template: String, values: Map<String, String>): String {
            val blockRegex = Regex("""\{([^}]+)\}""")
            return blockRegex.replace(template) { matchResult ->
                val blockContent = matchResult.groupValues[1]
                val placeholders = extractPlaceholderKeys(blockContent)
                val allResolved = placeholders.all { key ->
                    values.containsKey(key) && values[key]?.isNotBlank() == true
                }
                if (allResolved) {
                    blockContent
                } else {
                    ""
                }
            }
        }

        private fun processPlaceholdersWithDefaults(
            template: String,
            values: Map<String, String>
        ): String {
            val regex = Regex("""@(\w+)\?='([^']+)'""")
            return regex.replace(template) { matchResult ->
                val key = matchResult.groupValues[1]
                val defaultValue = matchResult.groupValues[2]
                val normalizedKey = normalizeKey(key)
                values[normalizedKey]?.takeIf { it.isNotBlank() } ?: defaultValue
            }
        }

        private fun processSimplePlaceholders(
            template: String,
            values: Map<String, String>
        ): String {
            val regex = Regex("""@(\w+)(?!\?=')""")
            return regex.replace(template) { matchResult ->
                val key = matchResult.groupValues[1]
                val normalizedKey = normalizeKey(key)
                values[normalizedKey]?.takeIf { it.isNotBlank() } ?: "@$key"
            }
        }

        private fun processLegacyPlaceholders(
            template: String,
            values: Map<String, String>
        ): String {
            val legacyMappings = mapOf(
                "<firstName>" to (values["firstName"] ?: values["first_name"] ?: ""),
                "<surname>" to (values["surname"] ?: ""),
                "<mpesaCode>" to (values["mpesaCode"] ?: values["mpesa_code"] ?: ""),
                "<amount>" to (values["amount"] ?: ""),
                "<offerName>" to (values["offerName"] ?: values["offer_name"] ?: ""),
                "<offerPrice>" to (values["offerPrice"] ?: values["offer_price"] ?: ""),
                "<topUpAmount>" to (values["topUpAmount"] ?: values["top_up_amount"] ?: ""),
            )

            return legacyMappings.entries.fold(template) { acc, (key, value) ->
                acc.replace(key, value)
            }
        }

        private fun extractPlaceholderKeys(text: String): List<String> {
            val regex = Regex("""@(\w+)(?:\?='[^']+')?""")
            return regex.findAll(text).map { it.groupValues[1] }.map { normalizeKey(it) }.toList()
        }

        private fun normalizeKey(key: String): String {
            return when {
                key.contains('_') -> key
                key.first().isUpperCase() -> key.replaceFirstChar { it.lowercase() }
                else -> key
            }
        }

        private fun String.toCamelCase(): String {
            return split('_').joinToString("") { part ->
                part.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
            }.replaceFirstChar { it.lowercase() }
        }

        private fun String.toSnakeCase(): String {
            return replace(Regex("([a-z])([A-Z])")) { result ->
                "${result.groupValues[1]}_${result.groupValues[2].lowercase()}"
            }.lowercase()
        }

        fun allPlaceHolders(): List<AutoReplyPlaceHolder> {
            return listOf(FirstName, Surname, MpesaCode, Amount, OfferName, OfferPrice)
        }
    }
}
