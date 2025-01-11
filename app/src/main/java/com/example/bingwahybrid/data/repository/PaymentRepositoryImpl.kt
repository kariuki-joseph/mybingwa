package com.example.bingwahybrid.data.repository

import com.example.bingwahybrid.data.local.dao.PrefsDao
import com.example.bingwahybrid.data.local.entity.PrefEntity
import com.example.bingwahybrid.domain.model.SubscriptionPackage
import com.example.bingwahybrid.domain.repository.PaymentRepository
import com.example.bingwahybrid.domain.utils.Constants
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PaymentRepositoryImpl @Inject constructor(
    private val prefsDao: PrefsDao
) : PaymentRepository {

    private var _subscriptionPackage: SubscriptionPackage? = null

    override fun setSubscription(subscriptionPackage: SubscriptionPackage) {
        _subscriptionPackage = subscriptionPackage
    }

    override fun getSubscription(): SubscriptionPackage? {
        return _subscriptionPackage
    }

    override suspend fun setAdminPaymentPhoneNumber(phoneNumber: String) {
        val setting = PrefEntity(Constants.KEY_ADMIN_PHONE, phoneNumber)
        prefsDao.set(setting)
    }

    override suspend fun getAdminSubscriptionNumber(): String {
        val setting = prefsDao.getSetting(Constants.KEY_ADMIN_PHONE)
        val phone = setting?.value ?: "0740382150"
        return phone
    }
}
