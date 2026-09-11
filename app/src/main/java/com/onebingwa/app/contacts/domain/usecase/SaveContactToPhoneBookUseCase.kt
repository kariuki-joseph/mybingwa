package com.onebingwa.app.contacts.domain.usecase

import android.accounts.Account
import android.accounts.AccountManager
import android.content.ContentProviderOperation
import android.content.Context
import android.net.Uri
import android.provider.ContactsContract
import android.util.Log
import com.onebingwa.app.contacts.domain.exceptions.ContactAlreadySavedException
import com.onebingwa.app.domain.enums.AppSetting
import com.onebingwa.app.settings.domain.repository.SettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "SaveContactToPhoneBook"
private const val GOOGLE_ACCOUNT_TYPE = "com.google"

@Singleton
class SaveContactToPhoneBookUseCase @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsRepository: SettingsRepository,
) {
    suspend operator fun invoke(phone: String, name: String) {
        if (!settingsRepository.getSetting(AppSetting.AUTO_SAVE_CONTACTS).toBoolean()) {
            return
        }

        try {
            if (name.trim() == phone.trim()) {
                return
            }

            val baseName = name
                .trim()
                .takeIf { it.isNotBlank() && it != phone }
                ?: phone

            val parts = baseName.split(" ").filter { it.isNotBlank() }
            val firstName = parts.firstOrNull().orEmpty()
            val lastName = parts.drop(1).joinToString(" ")
            val suffix = settingsRepository.getSetting(AppSetting.AUTO_SAVE_CONTACTS_SUFFIX)
                .trim()
                .ifBlank { "Bingwa" }

            val finalName = listOf(firstName, lastName, suffix)
                .filter { it.isNotBlank() }
                .joinToString(" ")

            saveContact(phone, finalName)
        } catch (e: ContactAlreadySavedException) {
            // Already present — nothing to do.
        } catch (e: SecurityException) {
            Log.e(TAG, "Permission denied while saving contact for $phone: ${e.message}", e)
        } catch (_: Exception) {
        }
    }

    private fun saveContact(phone: String, contactName: String): Boolean {
        if (isNumberInContacts(phone)) {
            throw ContactAlreadySavedException(phone)
        }

        val defaultAccount = getDefaultContactsAccount()
        val ops = ArrayList<ContentProviderOperation>().apply {
            add(
                ContentProviderOperation.newInsert(ContactsContract.RawContacts.CONTENT_URI)
                    .withValue(ContactsContract.RawContacts.ACCOUNT_TYPE, defaultAccount?.type)
                    .withValue(ContactsContract.RawContacts.ACCOUNT_NAME, defaultAccount?.name)
                    .build()
            )
            add(
                ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                    .withValueBackReference(ContactsContract.Data.RAW_CONTACT_ID, 0)
                    .withValue(
                        ContactsContract.Data.MIMETYPE,
                        ContactsContract.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE
                    )
                    .withValue(
                        ContactsContract.CommonDataKinds.StructuredName.DISPLAY_NAME,
                        contactName
                    )
                    .build()
            )
            add(
                ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                    .withValueBackReference(ContactsContract.Data.RAW_CONTACT_ID, 0)
                    .withValue(
                        ContactsContract.Data.MIMETYPE,
                        ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE
                    )
                    .withValue(
                        ContactsContract.CommonDataKinds.Phone.NUMBER,
                        normalizePhoneNumber(phone)
                    )
                    .withValue(
                        ContactsContract.CommonDataKinds.Phone.TYPE,
                        ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE
                    )
                    .build()
            )
        }
        context.contentResolver.applyBatch(ContactsContract.AUTHORITY, ops)
        return true
    }

    private fun normalizePhoneNumber(phone: String): String {
        return phone.replace(Regex("[^0-9+]"), "")
    }

    private fun isNumberInContacts(phoneNumber: String): Boolean {
        val normalizedPhone = normalizePhoneNumber(phoneNumber)
        val uri = Uri.withAppendedPath(
            ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
            Uri.encode(normalizedPhone)
        )
        context.contentResolver.query(
            uri,
            arrayOf(ContactsContract.PhoneLookup._ID),
            null,
            null,
            null
        )?.use {
            return it.moveToFirst()
        }
        return false
    }

    private fun getDefaultContactsAccount(): Account? {
        return AccountManager.get(context)
            .getAccountsByType(GOOGLE_ACCOUNT_TYPE)
            .sortedBy { it.name.lowercase() }
            .firstOrNull()
    }
}
