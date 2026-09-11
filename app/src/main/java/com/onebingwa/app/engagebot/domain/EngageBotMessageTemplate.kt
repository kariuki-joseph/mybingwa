package com.onebingwa.app.engagebot.domain

import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.transactions.domain.model.TransactionParty

/**
 * Lightweight template fill for EngageBot SMS copy (not auto-replies).
 * Supports `@token`, `@token?='default'`, optional `{ @token ... }` blocks,
 * and legacy angle-bracket tokens that may still exist in stored engage messages.
 */
object EngageBotMessageTemplate {
    fun render(template: String, values: Map<String, String>): String {
        val normalized = values.mapKeys { (key, _) -> key.toSnakeCase() }
        var result = template
        result = processOptionalBlocks(result, normalized)
        result = processWithDefaults(result, normalized)
        result = processSimple(result, normalized)
        result = processLegacy(result, normalized)
        return result.trim()
    }

    fun valuesFrom(transaction: Transaction): Map<String, String> {
        val customer = transaction.customer
        val parts = customer.name.split(" ")
        return mapOf(
            "first_name" to (parts.firstOrNull() ?: ""),
            "surname" to (parts.lastOrNull() ?: ""),
            "mpesa_code" to (transaction.mpesaCode ?: ""),
            "amount" to transaction.amount.toString(),
            "offer_name" to (transaction.offer?.name ?: ""),
            "offer_price" to (transaction.offer?.price?.toString() ?: ""),
            "phone" to customer.phone,
        )
    }

    fun valuesFrom(customer: TransactionParty): Map<String, String> {
        val parts = customer.name.split(" ")
        return mapOf(
            "first_name" to (parts.firstOrNull() ?: ""),
            "surname" to (parts.lastOrNull() ?: ""),
            "phone" to customer.phone,
        )
    }

    private fun processOptionalBlocks(template: String, values: Map<String, String>): String {
        return Regex("""\{([^}]+)\}""").replace(template) { match ->
            val block = match.groupValues[1]
            val keys = Regex("""@(\w+)(?:\?='[^']+')?""")
                .findAll(block)
                .map { it.groupValues[1].toSnakeCase() }
                .toList()
            val resolved = keys.all { key -> values[key]?.isNotBlank() == true }
            if (resolved) block else ""
        }
    }

    private fun processWithDefaults(template: String, values: Map<String, String>): String {
        return Regex("""@(\w+)\?='([^']+)'""").replace(template) { match ->
            val key = match.groupValues[1].toSnakeCase()
            values[key]?.takeIf { it.isNotBlank() } ?: match.groupValues[2]
        }
    }

    private fun processSimple(template: String, values: Map<String, String>): String {
        return Regex("""@(\w+)(?!\?=')""").replace(template) { match ->
            val raw = match.groupValues[1]
            values[raw.toSnakeCase()]?.takeIf { it.isNotBlank() } ?: "@$raw"
        }
    }

    private fun processLegacy(template: String, values: Map<String, String>): String {
        val legacy = mapOf(
            "<firstName>" to (values["first_name"] ?: ""),
            "<surname>" to (values["surname"] ?: ""),
            "<mpesaCode>" to (values["mpesa_code"] ?: ""),
            "<amount>" to (values["amount"] ?: ""),
            "<offerName>" to (values["offer_name"] ?: ""),
            "<offerPrice>" to (values["offer_price"] ?: ""),
            "<topUpAmount>" to (values["top_up_amount"] ?: ""),
        )
        return legacy.entries.fold(template) { acc, (token, value) -> acc.replace(token, value) }
    }

    private fun String.toSnakeCase(): String =
        replace(Regex("([a-z0-9])([A-Z])")) { "${it.groupValues[1]}_${it.groupValues[2].lowercase()}" }
            .lowercase()
}
