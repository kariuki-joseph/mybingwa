package com.example.bingwahybrid.data.contacts

import android.content.Context
import android.provider.ContactsContract
import android.telephony.TelephonyManager
import com.google.i18n.phonenumbers.NumberParseException
import com.google.i18n.phonenumbers.PhoneNumberUtil
import com.example.bingwahybrid.domain.contacts.model.DeviceContact
import com.example.bingwahybrid.domain.contacts.repository.DeviceContactsRepository
import com.example.bingwahybrid.domain.utils.appCustomerPhoneFromNormalizedE164
import com.example.bingwahybrid.domain.utils.normalizeE164ForLedger
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeviceContactsRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : DeviceContactsRepository {

    private val phoneNumberUtil: PhoneNumberUtil = PhoneNumberUtil.getInstance()

    override suspend fun readPhoneContacts(): List<DeviceContact> {
        val results = LinkedHashMap<String, DeviceContact>()
        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.NUMBER,
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
            ContactsContract.CommonDataKinds.Phone.LOOKUP_KEY,
        )
        context.contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            projection,
            null,
            null,
            null,
        )?.use { cursor ->
            val idxNumber = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
            val idxName = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
            val idxLookup = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.LOOKUP_KEY)
            while (cursor.moveToNext()) {
                val raw = cursor.getString(idxNumber) ?: continue
                val name = cursor.getString(idxName)?.trim().orEmpty().ifBlank { raw }
                val lookup = cursor.getString(idxLookup)
                val parsed = parsePhone(raw) ?: continue
                val (phoneKey, e164) = parsed
                if (!results.containsKey(phoneKey)) {
                    results[phoneKey] = DeviceContact(
                        displayName = name,
                        rawNumber = raw,
                        formattedNationalPhone = phoneKey,
                        e164 = e164,
                        contactLookupKey = lookup,
                    )
                }
            }
        }
        return results.values.toList()
    }

    private fun defaultCountryIso(): String {
        val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
        val iso = tm?.networkCountryIso?.takeIf { it.isNotBlank() }
            ?: tm?.simCountryIso?.takeIf { it.isNotBlank() }
            ?: "ke"
        return iso.uppercase()
    }

    private fun parsePhone(raw: String): Pair<String, String>? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        val region = defaultCountryIso()
        val e164Raw = try {
            val parsed = phoneNumberUtil.parse(trimmed, region)
            phoneNumberUtil.format(parsed, PhoneNumberUtil.PhoneNumberFormat.E164)
        } catch (_: NumberParseException) {
            explicitInternationalE164(trimmed) ?: return null
        }
        val normalized = normalizeE164ForLedger(e164Raw)
        val phoneKey = appCustomerPhoneFromNormalizedE164(normalized)
        return phoneKey to normalized
    }

    private fun explicitInternationalE164(raw: String): String? {
        val t = raw.trim()
        val digitsOnly: String = when {
            t.startsWith("+") -> t.drop(1).filter { it.isDigit() }
            t.startsWith("00") -> t.drop(2).filter { it.isDigit() }
            else -> return null
        }
        if (digitsOnly.length < 8) return null
        return "+$digitsOnly"
    }
}