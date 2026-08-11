package com.onebingwa.app.apikeys.domain.model

data class ApiKey(
    val id: String,
    val name: String,
    val keyPrefix: String,
    val scopes: List<String>,
    val lastUsedAt: String?,
    val expiresAt: String?,
)

data class CreatedApiKey(
    val apiKey: ApiKey,
    /** Full secret — returned only once at creation. */
    val key: String,
)

object ApiKeyScopes {
    const val TRANSACTIONS_WRITE = "transactions:write"

    val all: List<String> = listOf(TRANSACTIONS_WRITE)

    fun label(scope: String): String = when (scope) {
        TRANSACTIONS_WRITE -> "Transactions (write)"
        else -> scope
    }
}
