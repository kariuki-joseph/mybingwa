package com.onebingwa.app.successpatterns.infrastructure.adapter

import android.util.Log
import com.onebingwa.app.transactions.engine.utils.UssdUtils
import com.onebingwa.app.successpatterns.domain.model.SuccessPattern
import com.onebingwa.app.successpatterns.domain.model.SuccessPatternConfig
import com.onebingwa.app.successpatterns.domain.port.inbound.SuccessPatternsPort
import com.onebingwa.app.successpatterns.domain.port.outbound.SuccessPatternRemotePort
import com.onebingwa.app.successpatterns.domain.port.outbound.SuccessPatternStorePort
import java.util.concurrent.atomic.AtomicReference
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "SuccessPatterns"

@Singleton
class SuccessPatternsAdapter @Inject constructor(
    private val remote: SuccessPatternRemotePort,
    private val store: SuccessPatternStorePort,
) : SuccessPatternsPort {

    private data class CompiledPattern(
        val id: String,
        val priority: Int,
        val offerCodes: Set<String>?,
        val regex: Regex,
    )

    private val compiled = AtomicReference<List<CompiledPattern>>(emptyList())
    private val version = AtomicReference(0)

    init {
        reloadFromStore()
        UssdUtils.bindSuccessPatternsPort(this)
    }

    override suspend fun sync(force: Boolean) {
        val remoteConfig = remote.fetchConfig()
        val local = store.get()
        if (!force && local != null && local.version > remoteConfig.version) {
            Log.i(
                TAG,
                "Keeping local success patterns version=${local.version} (remote=${remoteConfig.version})",
            )
            return
        }
        if (!force &&
            local != null &&
            local.version == remoteConfig.version &&
            local.patterns == remoteConfig.patterns
        ) {
            Log.d(TAG, "Success patterns already at version=${remoteConfig.version}")
            return
        }
        store.save(remoteConfig)
        applyConfig(remoteConfig)
    }

    override fun isSuccessful(response: String, offerCode: String?): Boolean {
        val patterns = compiled.get()
        if (patterns.isNotEmpty()) {
            val code = offerCode?.trim()?.takeIf { it.isNotBlank() }?.lowercase()
            val scoped = if (code != null) {
                patterns.filter { it.offerCodes != null && code in it.offerCodes }
            } else {
                emptyList()
            }
            val globals = patterns.filter { it.offerCodes == null }

            val ordered = (scoped + globals).sortedBy { it.priority }
            val matched = ordered.firstOrNull { it.regex.containsMatchIn(response) }
            if (matched != null) {
                val scope = if (matched.offerCodes != null) {
                    "scoped offerCodes=${matched.offerCodes}"
                } else {
                    "global"
                }
                Log.i(
                    TAG,
                    "USSD success via remote pattern id=${matched.id} priority=${matched.priority} " +
                        "version=${version.get()} $scope offerCode=${offerCode ?: "-"}",
                )
                return true
            }
            // Remote list present but no match — still allow built-in fallback.
        }
        return UssdUtils.defaultIsSuccessfulResponse(response)
    }

    override fun localVersion(): Int = version.get()

    private fun reloadFromStore() {
        val config = store.get() ?: return
        applyConfig(config)
    }

    private fun applyConfig(config: SuccessPatternConfig) {
        val next = config.patterns
            .asSequence()
            .filter { it.enabled }
            .mapNotNull { it.toCompiledOrNull() }
            .sortedBy { it.priority }
            .toList()
        compiled.set(next)
        version.set(config.version)
        Log.i(TAG, "Loaded ${next.size} enabled success patterns (version=${config.version})")
    }

    private fun SuccessPattern.toCompiledOrNull(): CompiledPattern? {
        return try {
            val flags = if (regex.startsWith("(?i)") || regex.contains("(?i)")) {
                setOf(RegexOption.IGNORE_CASE)
            } else {
                emptySet()
            }
            // Kotlin Regex already honors inline (?i); extra IGNORE_CASE is fine.
            val compiledRegex = if (flags.isEmpty()) Regex(regex) else Regex(regex, flags)
            CompiledPattern(
                id = id,
                priority = priority,
                offerCodes = offerCodes
                    ?.map { it.trim() }
                    ?.filter { it.isNotBlank() }
                    ?.map { it.lowercase() }
                    ?.toSet()
                    ?.takeIf { it.isNotEmpty() },
                regex = compiledRegex,
            )
        } catch (e: Exception) {
            Log.w(TAG, "Skipping invalid success pattern id=$id", e)
            null
        }
    }
}
