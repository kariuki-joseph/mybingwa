package com.onebingwa.app.successpatterns.domain.model

/**
 * One success regex from GET /api/v1/success-patterns.
 * [id] is a server-generated UUID (REST resource id).
 */
data class SuccessPattern(
    val id: String,
    val regex: String,
    val enabled: Boolean,
    val priority: Int,
    /** Null/empty = global pattern. */
    val offerCodes: List<String>?,
)

/**
 * Versioned sync document returned by GET /api/v1/success-patterns.
 */
data class SuccessPatternConfig(
    val version: Int,
    val updatedAt: String,
    val patterns: List<SuccessPattern>,
)
