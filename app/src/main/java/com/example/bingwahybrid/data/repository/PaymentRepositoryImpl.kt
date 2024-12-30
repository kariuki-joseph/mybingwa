package com.example.bingwahybrid.data.repository

import com.example.bingwahybrid.data.local.dao.PrefsDao
import com.example.bingwahybrid.data.local.entity.PrefEntity
import com.example.bingwahybrid.domain.model.Subscription
import com.example.bingwahybrid.domain.repository.PaymentRepository
import com.example.bingwahybrid.domain.utils.Constants
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PaymentRepositoryImpl @Inject constructor(
    private val prefsDao: PrefsDao
) : PaymentRepository {

    private var _subscription: Subscription? = null

    override fun setSubscription(subscription: Subscription) {
        _subscription = subscription
    }

    override fun getSubscription(): Subscription? {
        return _subscription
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
