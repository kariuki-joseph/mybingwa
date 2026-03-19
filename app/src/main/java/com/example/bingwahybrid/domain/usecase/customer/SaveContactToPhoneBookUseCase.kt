package com.example.bingwahybrid.domain.usecase.customer

import android.content.ContentProviderOperation
import android.content.Context
import android.net.Uri
import android.provider.ContactsContract
import android.util.Log
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.repository.CustomerRepository
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.usecase.customer.exceptions.CustomerAlreadySavedInPhoneBookException
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

private const val TAG = "SaveContactToPhoneBook"

class SaveContactToPhoneBookUseCase @Inject constructor(
    private val customerRepository: CustomerRepository,
    private val settingsRepository: SettingsRepository,
    @ApplicationContext private val context: Context,
) {
    suspend operator fun invoke(phone: String) {
        if (!settingsRepository.getSetting(AppSetting.AUTO_SAVE_CONTACTS).toBoolean()) {
            return
        }

        try {
            val customer = customerRepository.getCustomerByPhone(phone)
            if (customer.name == customer.phone) {
                return
            }
            val parts = customer.name.split(" ")
            val firstName = parts.firstOrNull() ?: ""
            val lastName = if (parts.size > 1) parts.last() else ""
            val suffix = settingsRepository.getSetting(AppSetting.AUTO_SAVE_CONTACTS_SUFFIX)
                .trim()
                .ifBlank { "Bingwa" }
            val finalName = "$firstName $lastName $suffix".trim()
            val saved = saveContact(phone, finalName)
            if (saved) {
                customerRepository.markCustomerAsSavedInContacts(phone)
            }
        } catch (e: CustomerAlreadySavedInPhoneBookException) {
            customerRepository.markCustomerAsSavedInContacts(phone)
        } catch (e: SecurityException) {
            Log.e(TAG, "Permission denied while saving contact for $phone: ${e.message}", e)
        } catch (e: Exception) {
//            Log.e(TAG, "Failed to save contact for $phone: ${e.message}", e)
        }
    }

    private fun saveContact(phone: String, customerName: String): Boolean {
        if (isNumberInContacts(phone)) {
            throw CustomerAlreadySavedInPhoneBookException(phone)
        }
        val ops = ArrayList<ContentProviderOperation>().apply {
            // Insert raw contact
            add(
                ContentProviderOperation.newInsert(ContactsContract.RawContacts.CONTENT_URI)
                    .withValue(ContactsContract.RawContacts.ACCOUNT_TYPE, null)
                    .withValue(ContactsContract.RawContacts.ACCOUNT_NAME, null)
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
            val exists = it.count > 0
            return exists
        }
        return false
    }
} 