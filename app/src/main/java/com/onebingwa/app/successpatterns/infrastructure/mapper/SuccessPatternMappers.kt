package com.onebingwa.app.successpatterns.infrastructure.mapper

import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonParser
import com.onebingwa.app.successpatterns.domain.model.SuccessPattern
import com.onebingwa.app.successpatterns.domain.model.SuccessPatternConfig
import com.onebingwa.app.successpatterns.infrastructure.dto.StoredSuccessPatternConfigDto
import com.onebingwa.app.successpatterns.infrastructure.dto.StoredSuccessPatternDto
import com.onebingwa.app.successpatterns.infrastructure.dto.SuccessPatternConfigDto
import com.onebingwa.app.successpatterns.infrastructure.dto.SuccessPatternItemDto

fun SuccessPatternConfigDto.toDomain(): SuccessPatternConfig =
    SuccessPatternConfig.create(
        version = version,
        patterns = patterns.map { it.toDomain() },
    )

fun SuccessPatternItemDto.toDomain(): SuccessPattern =
    SuccessPattern(
        id = id,
        regex = regex,
        enabled = enabled,
        priority = priority,
        offerCodes = offerCodes.orEmpty(),
    )

fun SuccessPatternConfig.toStoredDto(): StoredSuccessPatternConfigDto =
    StoredSuccessPatternConfigDto(
        version = version,
        patterns = patterns().map { it.toStoredDto() },
    )

fun SuccessPattern.toStoredDto(): StoredSuccessPatternDto =
    StoredSuccessPatternDto(
        id = id,
        regex = regex,
        enabled = enabled,
        priority = priority,
        offerCodes = offerCodes,
    )

fun StoredSuccessPatternDto.toDomain(fallbackId: String? = null): SuccessPattern? {
    val resolvedId = id?.takeIf { it.isNotBlank() } ?: fallbackId?.takeIf { it.isNotBlank() }
        ?: return null
    val resolvedRegex = regex ?: return null
    return SuccessPattern(
        id = resolvedId,
        regex = resolvedRegex,
        enabled = enabled ?: true,
        priority = priority ?: 0,
        offerCodes = offerCodes.orEmpty(),
    )
}

fun storedSuccessPatternConfigFromJson(gson: Gson, json: String): SuccessPatternConfig? {
    return try {
        val root = JsonParser.parseString(json)
        if (!root.isJsonObject) return null
        val obj = root.asJsonObject
        val version = obj.get("version")
            ?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isNumber }
            ?.asInt
            ?: return null
        val patterns = parseStoredPatterns(gson, obj.get("patterns"))
        SuccessPatternConfig.reconstitute(version, patterns)
    } catch (_: Exception) {
        null
    }
}

private fun parseStoredPatterns(gson: Gson, element: JsonElement?): List<SuccessPattern> {
    if (element == null || element.isJsonNull) return emptyList()
    return when {
        element.isJsonArray -> element.asJsonArray.mapNotNull { parseStoredPattern(gson, it) }
        element.isJsonObject -> element.asJsonObject.entrySet().mapNotNull { (key, value) ->
            parseStoredPattern(gson, value, fallbackId = key)
        }
        else -> emptyList()
    }
}

private fun parseStoredPattern(
    gson: Gson,
    element: JsonElement,
    fallbackId: String? = null,
): SuccessPattern? {
    if (!element.isJsonObject) return null
    val dto = gson.fromJson(element, StoredSuccessPatternDto::class.java) ?: return null
    return dto.toDomain(fallbackId)
}
