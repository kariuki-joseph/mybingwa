package com.onebingwa.app.worker.domain

/**
 * Portal QR is join bootstrap only: version, enroll URL, join token.
 * The join token is not a credential. Never an API key.
 */
data class QrPayload(
    val v: Int,
    val u: String,
    val t: String,
) {
    init {
        require(v == 1) { "Unsupported QR version" }
        require(u.isNotBlank()) { "QR must include u" }
        require(t.isNotBlank()) { "QR must include t" }
    }

    fun previewUrl(): String = u.trimEnd('/') + "/" + t

    fun enrollUrl(): String = u.trimEnd('/')

    fun isConnect(): Boolean = u.contains("connect-enrollments", ignoreCase = true)
}
