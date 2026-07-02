package com.example.bingwahybrid.data.settings.repository

import com.example.bingwahybrid.data.local.dao.AuthorizedSenderDao
import com.example.bingwahybrid.data.features.mappers.toDomain
import com.example.bingwahybrid.data.devices.mappers.toDomain
import com.example.bingwahybrid.data.auth.mappers.toDomain
import com.example.bingwahybrid.data.auth.mappers.toEntity
import com.example.bingwahybrid.data.mappers.toDomain
import com.example.bingwahybrid.data.mappers.toEntity
import com.example.bingwahybrid.data.offers.mappers.toDomain
import com.example.bingwahybrid.data.offers.mappers.toEntity
import com.example.bingwahybrid.domain.sms.model.AuthorizedSender
import com.example.bingwahybrid.domain.settings.repository.AuthorizedSenderRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class AuthorizedSenderRepositoryImpl @Inject constructor(
    private val authorizedSenderDao: AuthorizedSenderDao
) : AuthorizedSenderRepository {
    override val authorizedSenders: Flow<List<AuthorizedSender>> =
        authorizedSenderDao.getAllAuthorizedSenders().map { entities ->
            entities.map { it.toDomain() }
        }

    override suspend fun addAuthorizedSender(sender: AuthorizedSender) {
        authorizedSenderDao.insert(sender.toEntity())
    }

    override suspend fun deleteSender(sender: AuthorizedSender) {
        authorizedSenderDao.delete(sender.toEntity())
    }

    override suspend fun isSenderAuthorized(sender: String): Boolean {
        return authorizedSenderDao.isSenderAuthorized(sender)
    }
}
