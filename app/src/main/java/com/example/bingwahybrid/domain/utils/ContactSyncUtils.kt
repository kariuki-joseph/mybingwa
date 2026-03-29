package com.example.bingwahybrid.domain.utils

import java.security.MessageDigest

private const val DEFAULT_E164_COUNTRY_CODE = "254"

fun normalizeNameSearchKey(name: String): String {
    return name.trim().lowercase().replace(Regex("\\s+"), " ")
}

fun phonebookContentHash(formattedNationalPhone: String, displayName: String): String {
    val payload = "${formattedNationalPhone.trim()}\n${displayName.trim()}"
    val digest = MessageDigest.getInstance("SHA-256").digest(payload.toByteArray(Charsets.UTF_8))
    return digest.joinToString("") { b -> "%02x".format(b) }
}

/** Normalizes to + and digits only for stable ledger keys. */
fun normalizeE164ForLedger(e164: String): String {
    val digits = e164.trim().removePrefix("+").filter { it.isDigit() }
    return "+$digits"
}

/**
 * Value stored in `phonebook_sync_ledger.syncKey`: E.164 when [e164] is present, else national form.
 */
fun phonebookLedgerSyncKey(e164: String?, formattedNationalPhone: String): String {
    val raw = e164?.trim()?.takeIf { it.isNotBlank() } ?: return formattedNationalPhone.trim()
    return normalizeE164ForLedger(raw)
}

fun appCustomerPhoneFromNormalizedE164(normalizedE164: String): String {
    if (normalizedE164.startsWith("+254") && normalizedE164.length >= 12) {
        val national = normalizedE164.removePrefix("+254")
        if (national.length == 9 && national.all { it.isDigit() }) return "0$national"
    }
    return normalizedE164
}

/**
 * Derives E.164 for Kenya when we only have the app's 10-digit local form (0 + 9 digits).
 * USSD and internal keys stay on [formatPhoneToTenDigits] output; this is for display/sync only.
 */
fun deriveKenyaE164FromNationalTenDigit(formattedTenDigitPhone: String): String? {
    val trimmed = formattedTenDigitPhone.trim()
    if (!trimmed.startsWith("0") || trimmed.length != 10) return null
    val national = trimmed.substring(1)
    if (national.length != 9 || !national.all { it.isDigit() }) return null
    return "+$DEFAULT_E164_COUNTRY_CODE$national"
}

fun digitsOnly(phone: String): String = phone.filter { it.isDigit() }
