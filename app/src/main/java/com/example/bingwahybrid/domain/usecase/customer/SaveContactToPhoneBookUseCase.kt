package com.example.bingwahybrid.domain.usecase.customer

import android.accounts.Account
import android.accounts.AccountManager
import android.content.ContentProviderOperation
import android.content.Context
import android.net.Uri
import android.provider.ContactsContract
import android.util.Log
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.customers.repository.CustomerRepository
import com.example.bingwahybrid.domain.settings.repository.SettingsRepository
import com.example.bingwahybrid.domain.usecase.customer.exceptions.CustomerAlreadySavedInPhoneBookException
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "SaveContactToPhoneBook"
private const val GOOGLE_ACCOUNT_TYPE = "com.google"

@Singleton
class SaveContactToPhoneBookUseCase @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsRepository: SettingsRepository,
    private val customerRepository: CustomerRepository,
) {
    suspend operator fun invoke(phone: String) {
        if (!settingsRepository.getSetting(AppSetting.AUTO_SAVE_CONTACTS).toBoolean()) {
            return
        }

        try {
            val customer = customerRepository.getCustomerByPhone(phone)

            if (customer.name.trim() == customer.phone.trim()) {
                return
            }

            val baseName = customer.name
                .trim()
                .takeIf { it.isNotBlank() && it != customer.phone }
                ?: customer.phone

            val parts = baseName.split(" ").filter { it.isNotBlank() }
            val firstName = parts.firstOrNull().orEmpty()
            val lastName = parts.drop(1).joinToString(" ")
            val suffix = settingsRepository.getSetting(AppSetting.AUTO_SAVE_CONTACTS_SUFFIX)
                .trim()
                .ifBlank { "Bingwa" }

            val finalName = listOf(firstName, lastName, suffix)
                .filter { it.isNotBlank() }
                .joinToString(" ")

            val saved = saveContact(phone, finalName)

            if (saved) {
                customerRepository.markCustomerAsSavedInContacts(phone)
            }
        } catch (e: CustomerAlreadySavedInPhoneBookException) {
            customerRepository.markCustomerAsSavedInContacts(phone)
        } catch (e: SecurityException) {
            Log.e(TAG, "Permission denied while saving contact for $phone: ${e.message}", e)
        } catch (e: Exception) {
        }
    }

    private fun saveContact(phone: String, customerName: String): Boolean {
        if (isNumberInContacts(phone)) {
            throw CustomerAlreadySavedInPhoneBookException(phone)
        }

        val defaultAccount = getDefaultContactsAccount()
        val ops = ArrayList<ContentProviderOperation>().apply {
            // Insert raw contact
            add(
                ContentProviderOperation.newInsert(ContactsContract.RawContacts.CONTENT_URI)
                    .withValue(ContactsContract.RawContacts.ACCOUNT_TYPE, defaultAccount?.type)
                    .withValue(ContactsContract.RawContacts.ACCOUNT_NAME, defaultAccount?.name)
                    .build()
            )
            // Insert name
            add(
                ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                    .withValueBackReference(ContactsContract.Data.RAW_CONTACT_ID, 0)
                    .withValue(
                        ContactsContract.Data.MIMETYPE,
                        ContactsContract.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE
                    )
                    .withValue(
                        ContactsContract.CommonDataKinds.StructuredName.DISPLAY_NAME,
                        customerName
                    )
                    .build()
            )
            // Insert phone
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
        try {
            context.contentResolver.applyBatch(ContactsContract.AUTHORITY, ops)
            return true
        } catch (e: Exception) {
            throw e
        }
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