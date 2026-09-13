package com.onebingwa.app.worker.domain

internal class Capabilities private constructor(
    private val tokens: List<String>,
) {
    fun includesRunUssd(): Boolean = ClusterCapability.RUN_USSD in tokens

    fun includesSendMessages(): Boolean = ClusterCapability.SEND_MESSAGES in tokens

    fun serializedTokens(): List<String> = tokens

    companion object {
        val NONE: Capabilities = Capabilities(emptyList())

        fun create(tokens: List<String>): Capabilities {
            val normalized = ArrayList<String>(tokens.size)
            val seen = HashSet<String>()
            for (raw in tokens) {
                val token = raw.trim()
                require(token.isNotEmpty()) { "Capability tokens must not be blank" }
                if (seen.add(token)) normalized += token
            }
            return Capabilities(normalized)
        }

        fun reconstitute(tokens: List<String>): Capabilities {
            val normalized = tokens.map { it.trim() }.filter { it.isNotBlank() }.distinct()
            return Capabilities(normalized)
        }
    }
}
